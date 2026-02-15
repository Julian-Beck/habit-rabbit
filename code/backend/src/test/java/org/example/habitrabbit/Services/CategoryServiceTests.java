package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.ConflictException;
import org.example.habitrabbit.Exceptions.ForbiddenException;
import org.example.habitrabbit.Exceptions.NotFoundException;
import org.example.habitrabbit.Exceptions.ValidationException;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTests {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private UserEntity testUser;
    private CategoryEntity testCategory;

    @BeforeEach
    void setUp() {
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setName("Ronaldo");

        testCategory = new CategoryEntity();
        testCategory.setId(10L);
        testCategory.setName("sports");
        testCategory.setUser(testUser);
    }

    @Test
    void create_shouldReturnCreatedCategory_whenValid() {
        when(categoryRepository.existsByNameAndUser_Id("sports", 1L)).thenReturn(false);

        // wichtig: CategoryService baut new CategoryEntity(trimmed, userId)
        // wir geben einfach irgendein Saved-Objekt zurück
        when(categoryRepository.save(any(CategoryEntity.class))).thenReturn(testCategory);

        CategoryEntity result = categoryService.create("sports", 1L);

        assertNotNull(result);
        assertEquals("sports", result.getName());
        assertEquals(10L, result.getId());

        verify(categoryRepository).save(any(CategoryEntity.class));
    }

    @Test
    void create_shouldThrowValidation_whenUserIdInvalid() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> categoryService.create("sports", 0L));
        assertEquals("UserId must be valid", ex.getMessage());

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowValidation_whenNameBlank() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> categoryService.create("   ", 1L));
        assertEquals("Name must not be blank", ex.getMessage());

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameAlreadyExists() {
        when(categoryRepository.existsByNameAndUser_Id("sports", 1L)).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class,
                () -> categoryService.create("sports", 1L));
        assertEquals("Category name already exists", ex.getMessage());

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getAllCategoriesForUser_shouldReturnSet() {
        when(categoryRepository.findAllByUser_Id(1L)).thenReturn(List.of(testCategory));

        Set<CategoryEntity> result = categoryService.getAllCategoriesForUser(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(testCategory));

        verify(categoryRepository).findAllByUser_Id(1L);
    }

    @Test
    void getAllCategoriesForUser_shouldThrowValidation_whenUserIdInvalid() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> categoryService.getAllCategoriesForUser(0L));
        assertEquals("UserId must be valid", ex.getMessage());

        verify(categoryRepository, never()).findAllByUser_Id(anyLong());
    }

    @Test
    void getByIdForOwner_shouldReturnCategory_whenOwned() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        CategoryEntity result = categoryService.getByIdForOwner(10L, 1L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals(testUser.getId(), result.getUser().getId());

        verify(categoryRepository).findById(10L);
    }

    @Test
    void getByIdForOwner_shouldThrowNotFound_whenCategoryMissing() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> categoryService.getByIdForOwner(10L, 1L));
        assertEquals("Category 10 not found", ex.getMessage());
    }

    @Test
    void getByIdForOwner_shouldThrowForbidden_whenNotOwner() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        ForbiddenException ex = assertThrows(ForbiddenException.class,
                () -> categoryService.getByIdForOwner(10L, 2L));
        assertEquals("Not owner of category 10", ex.getMessage());
    }

    @Test
    void delete_shouldDelete_whenOwned() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        categoryService.delete(10L, 1L);

        verify(categoryRepository).delete(testCategory);
    }

    @Test
    void delete_shouldThrowNotFound_whenMissing() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> categoryService.delete(10L, 1L));
        assertEquals("Category 10 not found", ex.getMessage());

        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void delete_shouldThrowForbidden_whenNotOwner() {
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        ForbiddenException ex = assertThrows(ForbiddenException.class,
                () -> categoryService.delete(10L, 2L));
        assertEquals("Not owner of category 10", ex.getMessage());

        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void update_shouldUpdateName_whenValidAndOwned() {
        CategoryUpdateDTO dto = new CategoryUpdateDTO();
        dto.setName("housework");

        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.save(any(CategoryEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryEntity result = categoryService.update(10L, dto, 1L);

        assertNotNull(result);
        assertEquals("housework", result.getName());
        assertEquals(10L, result.getId());

        verify(categoryRepository).save(any(CategoryEntity.class));
    }

    @Test
    void update_shouldThrowValidation_whenNameBlank() {
        CategoryUpdateDTO dto = new CategoryUpdateDTO();
        dto.setName("   ");

        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        ValidationException ex = assertThrows(ValidationException.class,
                () -> categoryService.update(10L, dto, 1L));
        assertEquals("Name must not be blank", ex.getMessage());

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void update_shouldThrowForbidden_whenNotOwner() {
        CategoryUpdateDTO dto = new CategoryUpdateDTO();
        dto.setName("cooking");

        when(categoryRepository.findById(10L)).thenReturn(Optional.of(testCategory));

        ForbiddenException ex = assertThrows(ForbiddenException.class,
                () -> categoryService.update(10L, dto, 2L));
        assertEquals("Not owner of category 10", ex.getMessage());

        verify(categoryRepository, never()).save(any());
    }
}
