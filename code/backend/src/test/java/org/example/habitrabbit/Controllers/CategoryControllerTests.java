package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class CategoryControllerTests {
    /**
     * Unit tests for CategoryController.
     * - CategoryService is mocked
     * - CookieService is mocked statically
     * - Only controller logic is tested
     */

    @Mock
    private CategoryService categoryService;

    private MockedStatic<CookieService> cookieMock;
    private CookieService cookieService;

    @InjectMocks
    private CategoryController categoryController;

    @BeforeEach
    public void setUp() {
        cookieMock = mockStatic(CookieService.class);
        cookieService = mock(CookieService.class);
        cookieMock.when(CookieService::getInstance).thenReturn(cookieService);
    }

    @AfterEach
    public void tearDown() {
        cookieMock.close();
    }

    @Test
    public void testGetAllCategoriesForUser_return200() {
        //create entity -> simulates what would come from the database
        CategoryEntity categoryEntity = new CategoryEntity();

        //user is present -> return ID 1L
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);

        //if service queries categories -> set with 1 category availabble
        when(categoryService.getAllCategoriesForUser(1L)).thenReturn(Set.of(categoryEntity));

        //call controller
        ResponseEntity<Set<CategoryEntity>> response = categoryController.getAllCategoriesForUser("cookie");

        //assertions
        assertEquals(200, response.getStatusCodeValue(), "for valid cookie it shoul return statuscode 200 ok");
        assertNotNull(response.getBody(), "responce body shouldnt be null");
        assertFalse(response.getBody().isEmpty(), "category list should not be empty");

    }

    @Test
    public void testGetAllCategoriesForUser_return401() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);
        ResponseEntity<Set<CategoryEntity>> response = categoryController.getAllCategoriesForUser("cookie");

        assertEquals(401, response.getStatusCodeValue(), "statuscode should be 401 if invalid cookie");

    }

    @Test
    public void testGetCategoryById_return200() {
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setId(1L);
        categoryEntity.setName("studies");

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(categoryService.getByIdForOwner(10L, 1L)).thenReturn(categoryEntity);

        ResponseEntity<CategoryEntity> response = categoryController.getCategoryById("cookie", 10L);

        assertEquals(200, response.getStatusCodeValue(), "for valid cookie it should return statuscode 200 ok");
        assertEquals(categoryEntity.getName(), response.getBody().getName(), "Category name should be correctly returned");
    }

    @Test
    public void testGetCategoryById_return401() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<CategoryEntity> response =
                categoryController.getCategoryById("cookie", 10L);

        assertEquals(401, response.getStatusCodeValue(), "statuscode should be 401 if invalid cookie");
    }

    @Test
    public void testUpdateCategory_return200() {

        CategoryUpdateDTO updateDTO = new CategoryUpdateDTO();
        updateDTO.setName("studies");//change category name into studies

        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setName("studies"); //category updated

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(categoryService.update(5L, updateDTO, 1L)).thenReturn(categoryEntity);

        ResponseEntity<CategoryEntity> response = categoryController.updateCategory("cookie", 5L, updateDTO);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("studies", response.getBody().getName(), "name in response body should match the category name");

    }

    @Test
    public void testUpdateCategory_return401() {
        CategoryUpdateDTO dto = new CategoryUpdateDTO();

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<CategoryEntity> response =
                categoryController.updateCategory("cookie", 5L, dto);

        assertEquals(401, response.getStatusCodeValue(),
                "for invalid cookie it should return statuscode 401 while update");
    }

    @Test
    public void testCreateCategory_return200() {
        CategoryCreateDTO createDTO = new CategoryCreateDTO();
        createDTO.setName("work");

        CategoryEntity createdCategoryEntity= new CategoryEntity();
        createdCategoryEntity.setName("work"); //created

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(categoryService.create("work", 1L)).thenReturn(createdCategoryEntity);

        ResponseEntity<CategoryEntity> response = categoryController.createCategory("cookie", createDTO);

        assertEquals(201, response.getStatusCodeValue(), "statuscode should be 201 created");
        assertEquals("work", response.getBody().getName(),"category name should be set correctly");

    }

    @Test
    public void testCreateCategory_return401() {
        CategoryCreateDTO categoryCreateDTO = new CategoryCreateDTO();

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<CategoryEntity> response = categoryController
                .createCategory("cookie", categoryCreateDTO);

        assertEquals(401, response.getStatusCodeValue(), "for invalid cookie = statuscode 401");

    }
    @Test
    public void testDeleteCategory_return204() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);

        ResponseEntity<Void> response =
                categoryController.deleteCategory("cookie", 3L);

        assertEquals(204, response.getStatusCodeValue(), "Statuscode ahould be 204 no content");
        verify(categoryService).delete(3L, 1L);
    }

    @Test
    void deleteCategory_shouldReturn401_whenCookieInvalid() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<Void> response = categoryController.deleteCategory("cookie", 3L);

        assertEquals(401, response.getStatusCodeValue(), "invalid cookie = statuscode should be 401");

        //verifies that service is never called
        verify(categoryService, never()).delete(anyLong(), anyLong());
    }
}