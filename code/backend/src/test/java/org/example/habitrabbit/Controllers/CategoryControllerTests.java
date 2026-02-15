package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Exceptions.UnauthorizedException;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.CookieService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTests {

    @Mock
    private CategoryService categoryService;

    @Mock
    private CookieService cookieService;

    @InjectMocks private CategoryController categoryController;


    @Test
    void testGetAllCategoriesForUser_return200() {
        CategoryEntity categoryEntity = new CategoryEntity();

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(categoryService.getAllCategoriesForUser(1L)).thenReturn(Set.of(categoryEntity));

        ResponseEntity<Set<CategoryEntity>> response = categoryController.getAllCategoriesForUser("cookie");

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
    }

    @Test
    void testGetAllCategoriesForUser_throws401() {
        when(cookieService.requireUserId("cookie")).thenThrow(new UnauthorizedException("invalid cookie"));

        assertThrows(UnauthorizedException.class, () ->
                categoryController.getAllCategoriesForUser("cookie")
        );

        verify(categoryService, never()).getAllCategoriesForUser(anyLong());
    }

    @Test
    void testGetCategoryById_return200() {
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setId(10L);
        categoryEntity.setName("studies");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(categoryService.getByIdForOwner(10L, 1L)).thenReturn(categoryEntity);

        ResponseEntity<CategoryEntity> response = categoryController.getCategoryById("cookie", 10L);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("studies", response.getBody().getName());
    }

    @Test
    void testGetCategoryById_throws401() {
        when(cookieService.requireUserId("cookie")).thenThrow(new UnauthorizedException("invalid cookie"));

        assertThrows(UnauthorizedException.class, () ->
                categoryController.getCategoryById("cookie", 10L)
        );

        verify(categoryService, never()).getByIdForOwner(anyLong(), anyLong());
    }

    @Test
    void testUpdateCategory_return200() {
        CategoryUpdateDTO updateDTO = new CategoryUpdateDTO();
        updateDTO.setName("studies");

        CategoryEntity updated = new CategoryEntity();
        updated.setName("studies");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(categoryService.update(5L, updateDTO, 1L)).thenReturn(updated);

        ResponseEntity<CategoryEntity> response = categoryController.updateCategory("cookie", 5L, updateDTO);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("studies", response.getBody().getName());
    }

    @Test
    void testUpdateCategory_throws401() {
        when(cookieService.requireUserId("cookie")).thenThrow(new UnauthorizedException("invalid cookie"));

        assertThrows(UnauthorizedException.class, () ->
                categoryController.updateCategory("cookie", 5L, new CategoryUpdateDTO())
        );

        verify(categoryService, never()).update(anyLong(), any(), anyLong());
    }

    @Test
    void testCreateCategory_return201() {
        CategoryCreateDTO createDTO = new CategoryCreateDTO();
        createDTO.setName("work");

        CategoryEntity created = new CategoryEntity();
        created.setName("work");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(categoryService.create("work", 1L)).thenReturn(created);

        ResponseEntity<CategoryEntity> response = categoryController.createCategory("cookie", createDTO);

        assertEquals(201, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("work", response.getBody().getName());
    }

    @Test
    void testCreateCategory_throws401() {
        when(cookieService.requireUserId("cookie")).thenThrow(new UnauthorizedException("invalid cookie"));

        assertThrows(UnauthorizedException.class, () ->
                categoryController.createCategory("cookie", new CategoryCreateDTO())
        );

        verify(categoryService, never()).create(anyString(), anyLong());
    }

    @Test
    void testDeleteCategory_return204() {
        when(cookieService.requireUserId("cookie")).thenReturn(1L);

        ResponseEntity<Void> response = categoryController.deleteCategory("cookie", 3L);

        assertEquals(204, response.getStatusCodeValue());
        verify(categoryService).delete(3L, 1L);
    }

    @Test
    void deleteCategory_throws401_whenCookieInvalid() {
        when(cookieService.requireUserId("cookie")).thenThrow(new UnauthorizedException("invalid cookie"));

        assertThrows(UnauthorizedException.class, () ->
                categoryController.deleteCategory("cookie", 3L)
        );

        verify(categoryService, never()).delete(anyLong(), anyLong());
    }
}
