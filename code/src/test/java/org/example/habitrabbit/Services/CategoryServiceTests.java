package org.example.habitrabbit.Services;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.List;
import java.util.Optional;


import static java.nio.file.Files.delete;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTests {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CategoryService categoryService;

    private UserEntity testUser;
    private CategoryEntity testCategory;

    @BeforeEach
    public void setUp() {
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setName("Ronaldo");

        testCategory = new CategoryEntity();
        testCategory.setId(10L);
        testCategory.setName("sports");
        testCategory.setUser(testUser);
    }

    @Test
    public void testCreateCategory_SUCCESSFULLY() {

        when(categoryRepository.existsByNameAndUser_Id(testCategory.getName(), testUser.getId())).thenReturn(false);
        when(categoryRepository.save(any(CategoryEntity.class))).thenReturn(testCategory);

        CategoryEntity result = categoryService.create((testCategory.getName()), testUser.getId());

        assertNotNull(result, "Created category should not be null");
        assertEquals("sports", result.getName(), "Category name should be sports");
        assertEquals(testCategory.getId(), result.getId(), "Category id should 10L");

        verify(categoryRepository, times(1)).save(any(CategoryEntity.class));
    }

//    @Test
//    public void testCreateCategory_FAILED_userNotFound() {
//
//        when(userRepository.findById(testUser.getId())).thenReturn(Optional.empty());
//
//        RuntimeException runEx = assertThrows(RuntimeException.class,
//                () -> categoryService.create(testUser.getId(), categoryDTO), "created category without user should throw exception");
//
//        assertTrue(runEx.getMessage().contains("User not found"));
//        verify(categoryRepository.never()).save(any());
//    }

    @Test
    public void testCreateCategory_FAILED_alreadyExists() {
        when(categoryRepository.existsByNameAndUser_Id(testCategory.getName(), testUser.getId())).thenReturn(true);

        RuntimeException runEx = assertThrows(RuntimeException.class, () -> categoryService.create((testCategory.getName()), testUser.getId()), "Category already exists --> exception");
        assertEquals("Category name already exists", runEx.getMessage());
    }

    @Test
    public void getAllForUser_SUCCESSFULLY() {
        when(categoryRepository.findAllByUser_Id(testUser.getId())).thenReturn(List.of(testCategory));

        Set<CategoryEntity> catResult = categoryService.getAllCategoriesForUser(testUser.getId());

        assertNotNull(catResult, "Category amount should not be null --> categories exist");
        assertEquals(1, catResult.size(), "getAllCategoriesForUser should return 1");
        assertTrue(catResult.contains(testCategory));
    }


    @Test
    public void getCategoryByIdForOwner_SUCCESSFULLY() {
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));

        CategoryEntity result = categoryService.getByIdForOwner(testCategory.getId(), testUser.getId());

        assertNotNull(result, "getCategoryByIdForOwner should not be null");
        assertEquals(testCategory.getId(), result.getId(), "Category id should match result");
        assertEquals(testUser, result.getUser(), "Category should belongs to user with name Ronaldo");
        verify(categoryRepository).findById(testCategory.getId());

    }

    @Test
    public void getCategoryByIdForOwner_FAILED_categoryNotFound() {
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.empty());
        RuntimeException runEx = assertThrows(RuntimeException.class,
                () -> categoryService.getByIdForOwner(testCategory.getId(), testUser.getId()),
                "getByIdForOwner should throw exception");

        assertTrue(runEx.getMessage().contains("Category 10 not found"));

    }

    @Test
    void getCategoryByIdForOwner_FAILED_forbidden() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        RuntimeException runEx = assertThrows(RuntimeException.class,
                () -> categoryService.getByIdForOwner(10L, 2L),
                "unknown user shouldnt have access to category");

        assertEquals("Forbidden", runEx.getMessage());
    }

    @Test
    public void deleteCategory_SUCCESSFULLY() {
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));
        categoryService.delete(testCategory.getId(), testUser.getId());
        verify(categoryRepository).delete(testCategory);

    }

    @Test
    public void deleteCategory_FAILED_catNotFound() {
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.empty());

        RuntimeException runEx = assertThrows(RuntimeException.class,
                () -> categoryService.delete(testCategory.getId(), testUser.getId()),
                "deleting not existing vstegory should throw exception");

        assertEquals("Category 10 not found", runEx.getMessage());
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    public void deleteCategory_FAILED_forbidden() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.delete(10L, 2L), "only user can delete categorys");

        assertEquals("Forbidden", ex.getMessage());

        verify(categoryRepository, never()).delete(any());
    }

    @Test
    public void updateCategory_SUCCESSFULLY() {
        CategoryUpdateDTO updateCatDTO = new CategoryUpdateDTO();
        updateCatDTO.setName("housework");

        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(any(CategoryEntity.class))).thenReturn(testCategory);

        CategoryEntity result = categoryService.update(testCategory.getId(),updateCatDTO, testUser.getId());

        assertNotNull(result, "updateCategory should not be null");
        assertEquals("housework", result.getName(), "Category name should match result");
        assertEquals(testCategory.getId(), result.getId(), "Category should belong to right User");

    }

    @Test
    public void updateCategory_FAILED_nameBlank() {
        CategoryUpdateDTO updateCatDTO = new CategoryUpdateDTO();
        updateCatDTO.setName("");

        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));

        RuntimeException runEx = assertThrows(RuntimeException.class, ()
        -> categoryService.update(testCategory.getId(),updateCatDTO, testUser.getId()),
                "updateCategory should throw exception for empty name");

        assertEquals("Name must not be blank", runEx.getMessage());

    }

    @Test
    public void updateCategory_FAILED_forbidden() {
        CategoryUpdateDTO updateCatDTO = new CategoryUpdateDTO();
        updateCatDTO.setName("cooking");

        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));

        RuntimeException runEx = assertThrows(RuntimeException.class, () ->
                categoryService.update(testCategory.getId(), updateCatDTO, 2L), "no acces for unnown user");
        assertEquals("Forbidden", runEx.getMessage());
    }
}

