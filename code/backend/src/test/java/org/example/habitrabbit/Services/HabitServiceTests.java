package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.ConflictException;
import org.example.habitrabbit.Exceptions.ForbiddenException;
import org.example.habitrabbit.Exceptions.NotFoundException;
import org.example.habitrabbit.Exceptions.ValidationException;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.example.habitrabbit.Entities.FrequencyOfHabit.DAILY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitServiceTests {

    @Mock private HabitRepository habitRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private UserRepository userRepository;
    @Mock private TrackerService trackerService;

    @InjectMocks
    private HabitService habitService;

    private UserEntity user1;
    private UserEntity user2;
    private CategoryEntity categoryOwnedByUser1;
    private CategoryEntity categoryOwnedByUser2;
    private HabitEntity habitOwnedByUser1;

    @BeforeEach
    void setUp() {
        user1 = new UserEntity();
        user1.setId(1L);
        user1.setName("Emma");

        user2 = new UserEntity();
        user2.setId(2L);
        user2.setName("Harshenee");

        categoryOwnedByUser1 = new CategoryEntity();
        categoryOwnedByUser1.setId(2L);
        categoryOwnedByUser1.setName("studies");
        categoryOwnedByUser1.setUser(user1);

        categoryOwnedByUser2 = new CategoryEntity();
        categoryOwnedByUser2.setId(99L);
        categoryOwnedByUser2.setName("private");
        categoryOwnedByUser2.setUser(user2);

        habitOwnedByUser1 = new HabitEntity();
        habitOwnedByUser1.setId(3L);
        habitOwnedByUser1.setName("work on SE3 project");
        habitOwnedByUser1.setUser(user1);
        habitOwnedByUser1.setCategory(categoryOwnedByUser1);
        habitOwnedByUser1.setFrequency(DAILY);
    }

    @Test
    void create_shouldThrowConflict_whenNameAlreadyExists() {
        HabitCreateDTO dto = new HabitCreateDTO("work on SE3 project", categoryOwnedByUser1.getId(), DAILY);

        when(habitRepository.existsByNameAndUser_Id(dto.getName(), user1.getId())).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> habitService.create(user1.getId(), dto));
        assertEquals("Habit name already exists", ex.getMessage());

        verify(habitRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowValidation_whenNameBlank() {
        HabitCreateDTO dto = new HabitCreateDTO("   ", categoryOwnedByUser1.getId(), DAILY);

        ValidationException ex = assertThrows(ValidationException.class, () -> habitService.create(user1.getId(), dto));
        assertEquals("Name must not be blank", ex.getMessage());

        verify(habitRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowNotFound_whenCategoryMissing() {
        long missingCategoryId = 1111L;
        HabitCreateDTO dto = new HabitCreateDTO("work on SE3 project", missingCategoryId, DAILY);

        when(habitRepository.existsByNameAndUser_Id(dto.getName(), user1.getId())).thenReturn(false);
        when(categoryRepository.findById(missingCategoryId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> habitService.create(user1.getId(), dto));
        assertEquals("Category 1111 not found", ex.getMessage());

        verify(habitRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowForbidden_whenCategoryNotOwnedByUser() {
        HabitCreateDTO dto = new HabitCreateDTO("work on SE3 project", categoryOwnedByUser2.getId(), DAILY);

        when(habitRepository.existsByNameAndUser_Id(dto.getName(), user1.getId())).thenReturn(false);
        when(categoryRepository.findById(categoryOwnedByUser2.getId())).thenReturn(Optional.of(categoryOwnedByUser2));

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> habitService.create(user1.getId(), dto));
        assertEquals("Not owner of category " + categoryOwnedByUser2.getId(), ex.getMessage());

        verify(habitRepository, never()).save(any());
    }

    @Test
    void create_shouldReturnCreatedHabit_whenValid() {
        HabitCreateDTO createDTO = new HabitCreateDTO("new habit", categoryOwnedByUser1.getId(), DAILY);

        when(habitRepository.existsByNameAndUser_Id(createDTO.getName(), user1.getId())).thenReturn(false);
        when(categoryRepository.findById(categoryOwnedByUser1.getId())).thenReturn(Optional.of(categoryOwnedByUser1));

        HabitEntity saved = new HabitEntity();
        saved.setId(10L);
        saved.setName("new habit");
        saved.setUser(user1);
        saved.setCategory(categoryOwnedByUser1);
        saved.setFrequency(DAILY);

        when(userRepository.findById(user1.getId())).thenReturn(Optional.of(user1));
        when(habitRepository.save(any(HabitEntity.class))).thenReturn(saved);

        HabitEntity result = habitService.create(user1.getId(), createDTO);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("new habit", result.getName());
        assertEquals(DAILY, result.getFrequency());
        assertEquals(categoryOwnedByUser1.getId(), result.getCategory().getId());

        verify(habitRepository).save(any(HabitEntity.class));
    }

    @Test
    void getByIdForOwner_shouldReturnHabit_whenExists() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.of(habitOwnedByUser1));

        HabitEntity result = habitService.getByIdForOwner(3L, 1L);

        assertNotNull(result);
        assertEquals(habitOwnedByUser1, result);
    }

    @Test
    void getByIdForOwner_shouldThrowNotFound_whenMissing() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> habitService.getByIdForOwner(3L, 1L));
    }

    @Test
    void getAllForUser_shouldMarkDoneForToday() {
        when(habitRepository.findAllByUser_Id(user1.getId())).thenReturn(List.of(habitOwnedByUser1));
        when(trackerService.isHabitDone(habitOwnedByUser1)).thenReturn(true);

        List<HabitEntity> result = habitService.getAllForUser(user1.getId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isDoneForToday());

        verify(habitRepository).findAllByUser_Id(user1.getId());
        verify(trackerService).isHabitDone(habitOwnedByUser1);
    }

    @Test
    void delete_shouldDelete_whenExistsAndOwned() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.of(habitOwnedByUser1));

        habitService.delete(3L, 1L);

        verify(habitRepository).delete(habitOwnedByUser1);
    }

    @Test
    void delete_shouldThrowNotFound_whenMissing() {
        when(habitRepository.findByIdAndUser_Id(3L, 1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> habitService.delete(3L, 1L));
        verify(habitRepository, never()).delete(any());
    }

    @Test
    void getAllForUserByCategory_shouldReturnHabits_whenOwnedCategory() {
        when(categoryRepository.findById(categoryOwnedByUser1.getId())).thenReturn(Optional.of(categoryOwnedByUser1));
        when(habitRepository.findAllByUser_IdAndCategory_Id(user1.getId(), categoryOwnedByUser1.getId()))
                .thenReturn(List.of(habitOwnedByUser1));
        when(trackerService.isHabitDone(habitOwnedByUser1)).thenReturn(true);

        List<HabitEntity> result = habitService.getAllForUserByCategory(user1.getId(), categoryOwnedByUser1.getId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).isDoneForToday());
    }

    @Test
    void getAllForUserByCategory_shouldThrowNotFound_whenCategoryMissing() {
        long missingCategoryId = 33L;
        when(categoryRepository.findById(missingCategoryId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> habitService.getAllForUserByCategory(user1.getId(), missingCategoryId));
        assertEquals("Category 33 not found", ex.getMessage());
    }

    @Test
    void getAllForUserByCategory_shouldThrowForbidden_whenCategoryNotOwned() {
        when(categoryRepository.findById(categoryOwnedByUser2.getId())).thenReturn(Optional.of(categoryOwnedByUser2));

        ForbiddenException ex = assertThrows(ForbiddenException.class,
                () -> habitService.getAllForUserByCategory(user1.getId(), categoryOwnedByUser2.getId()));
        assertEquals("Not owner of category " + categoryOwnedByUser2.getId(), ex.getMessage());
    }
}
