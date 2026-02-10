package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.example.habitrabbit.Entities.FrequencyOfHabit.DAILY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HabitServiceTests {

    @Mock
    private HabitRepository habitRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TrackerService trackerService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private HabitService habitService;

    private UserEntity testUser;
    private CategoryEntity testCategory;
    private HabitEntity testHabit;

    @BeforeEach
    public void setUp() {
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setName("Emma");

        testCategory = new CategoryEntity();
        testCategory.setId(2L);
        testCategory.setName("studies");
        testCategory.setUser(testUser);

        testHabit = new HabitEntity();
        testHabit.setId(3L);
        testHabit.setName("work on SE3 project");
        testHabit.setUser(testUser);
        testHabit.setCategory(testCategory);
        testHabit.setFrequency(DAILY);

    }

    @Test
    public void testCreateHabit_SUCCESFULLY() {
        HabitCreateDTO habitCreateDTO = new HabitCreateDTO();
        habitCreateDTO.setName("work on SE3 project");
        habitCreateDTO.setCategoryId(2L);
        habitCreateDTO.setFrequency(DAILY);

        when(habitRepository.existsByNameAndUser_Id(habitCreateDTO.getName(), testUser.getId())).thenReturn(false);
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(habitRepository.save(any(HabitEntity.class))).thenReturn(testHabit);

        HabitEntity result = habitService.create(1L, habitCreateDTO);
        assertNotNull(result, "Habit should be created");
        assertEquals(testHabit.getName(), result.getName(), "Habitname ahould MATCH dto input");
        assertEquals(testCategory.getName(), result.getCategory().getName(), "Category should be set");
        assertEquals(testUser, result.getUser(), "User set");
        assertEquals(DAILY, result.getFrequency(), "Frequency should be DAILY");

        verify(habitRepository, times(1)).save(any(HabitEntity.class));
    }

    @Test
    public void testCreateHabit_FAILED_HabitNameAlreadyExists() {
        HabitCreateDTO habitCreateDTO = new HabitCreateDTO("work on SE3 project", testCategory.getId(), FrequencyOfHabit.DAILY);

        when(habitRepository.existsByNameAndUser_Id(habitCreateDTO.getName(), testUser.getId())).thenReturn(true);

        RuntimeException runEx = assertThrows(RuntimeException.class, () -> habitService.create(1L, habitCreateDTO));
        assertEquals("Habit name already exists", runEx.getMessage());

    }

    @Test
    public void testCreateHabit_FAILED_nameBlank() {
        HabitCreateDTO habitCreateDTO = new HabitCreateDTO("", testCategory.getId(), FrequencyOfHabit.DAILY);
        RuntimeException runEx = assertThrows(RuntimeException.class, () -> habitService.create(1L, habitCreateDTO));
        assertEquals("Name must not be blank", runEx.getMessage());
    }

    @Test
    public void testCreateHabit_FAILED_categoryNotFound() {
        HabitCreateDTO habitCreateDTO = new HabitCreateDTO("work on SE3 project", 1111L, DAILY);

        when(habitRepository.existsByNameAndUser_Id(habitCreateDTO.getName(), testUser.getId())).thenReturn(false);
        when(categoryRepository.findById(habitCreateDTO.getCategoryId())).thenReturn(Optional.empty());

        RuntimeException runEx = assertThrows(RuntimeException.class, () -> habitService.create(1L, habitCreateDTO));

        assertEquals("Category 1111 not found", runEx.getMessage());

    }

    @Test
    public void testCreateHabit_FAILED_categoryNotOwnedByUser() {
        //create a second unknown user
        UserEntity user2 = new UserEntity();
        user2.setId(2L);
        user2.setName("Harshenee");

        //assign our testcategory to external user
        testCategory.setUser(user2);

        //create dto with id of category which no longer belongs to user emma
        HabitCreateDTO habitCreateDTO = new HabitCreateDTO("work on SE3 project", testCategory.getId(), DAILY);

        when(habitRepository.existsByNameAndUser_Id(habitCreateDTO.getName(), testUser.getId())).thenReturn(false);
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));

        RuntimeException runEx = assertThrows(RuntimeException.class, () -> habitService.create(1L, habitCreateDTO));
        assertEquals("Forbidden", runEx.getMessage());
    }

    @Test
    public void testGetByIdForOwner() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.of(testHabit));

        HabitEntity result = habitService.getByIdForOwner(3L, 1L);

        assertNotNull(result, "Habit should be found and not null");
        assertEquals(testHabit, result, "returned habit must match mocked habit");
    }

    @Test
    public void testGetByIdForOwner_FAILED_notFound() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> habitService.getByIdForOwner(3L, 1L));
    }


    @Test
    public void testGetAllHabitsForUser() {
        when(habitRepository.findAllByUser_Id(testUser.getId())).thenReturn(List.of(testHabit));
        when(trackerService.isHabitDone(testHabit)).thenReturn(true);

        List<HabitEntity> result = habitService.getAllForUser(testUser.getId());
        assertNotNull(result, "Habit should be found and not null");
        assertEquals(1, result.size(), "The list only contains 1 habit");
        assertTrue(result.get(0).isDoneForToday(), "done for today method should be true");

        verify(habitRepository, times(1)).findAllByUser_Id(testUser.getId());
        verify(trackerService, times(1)).isHabitDone(testHabit);
    }

    @Test
    public void testDeleteHabit_succesfully() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.of(testHabit));

        habitService.delete(3L, 1L);
        verify(habitRepository).delete(testHabit);

    }

    @Test
    public void testDeleteHabit_FAILED_notFound() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> habitService.delete(3L, 1L));

    }

    @Test
    public void testGetAllHabitsForUserByCategory_SUCCESSFULL() {
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));
        when(habitRepository.findAllByUser_IdAndCategory_Id(testUser.getId(), testCategory.getId())).thenReturn(List.of(testHabit));
        when(trackerService.isHabitDone(testHabit)).thenReturn(true);

        List<HabitEntity> result = habitService.getAllForUserByCategory(testUser.getId(), testCategory.getId());
        assertNotNull(result, "Habit should be found and not null");
        assertEquals(1, result.size(), "The list only contains 1 habit");
        assertTrue(result.get(0).isDoneForToday(), "habit should be marked as done for today");
    }

    @Test
    public void testGetAllHabitsForUserByCategory_FAILED_categoryNotFound() {
        Long nonexistentCategoryId =33L;
        when(categoryRepository.findById(nonexistentCategoryId)).thenReturn(Optional.empty());
        RuntimeException runEx= assertThrows(RuntimeException.class,
                () -> habitService.getAllForUserByCategory(testUser.getId(), nonexistentCategoryId));
        assertEquals("Category 33 not found", runEx.getMessage());
    }

    @Test
    public void testGetAllHabitsForUserByCategory_FAILED_caseForbidden() {
        //created new user harshenee
        UserEntity user2 = new UserEntity();
        user2.setId(88L);
        user2.setName("Harshenee");

        //testcategory object belongs to harshenee (id88)
        testCategory.setUser(user2);

        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));
        //Emma tries getting  category with id2 --> belongs to user with id 88
        RuntimeException runEx = assertThrows(RuntimeException.class, () -> habitService.getAllForUserByCategory(1L, testCategory.getId()));
        assertEquals("Forbidden", runEx.getMessage());


    }
}
