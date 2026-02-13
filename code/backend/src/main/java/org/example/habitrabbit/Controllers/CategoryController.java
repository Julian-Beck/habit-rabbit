package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.CookieService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * REST controller for managing habit categories.
 * Provides endpoints for creating, reading, updating, and deleting categories
 * while ensuring user authentication via cookies.
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {
    private final CategoryService categoryService;

    /**
     * Constructs a new CategoryController with the required service.
     *
     * @param categoryService the service handling category business logic
     */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Retrieves all categories belonging to the authenticated user.
     *
     * @param cookie the session cookie containing user authentication data
     * @return a ResponseEntity containing the set of categories, or 401 Unauthorized if the session is invalid
     */
    @GetMapping("/all")
    public ResponseEntity<Set<CategoryEntity>> getAllCategoriesForUser(
            @RequestHeader(HttpHeaders.COOKIE) String cookie
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        Set<CategoryEntity> categories = categoryService.getAllCategoriesForUser(userId);
        return ResponseEntity.ok(categories);
    }

    /**
     * Retrieves a specific category by its ID, ensuring the requester is the owner.
     *
     * @param cookie     the session cookie for authentication
     * @param categoryId the ID of the category to retrieve
     * @return the requested CategoryEntity, or 401 Unauthorized if the session is invalid
     */
    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryEntity> getCategoryById(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long categoryId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(categoryService.getByIdForOwner(categoryId, userId));
    }

    /**
     * Updates an existing category for the authenticated user.
     *
     * @param cookie     the session cookie for authentication
     * @param categoryId the ID of the category to update
     * @param dto        the data transfer object containing updated category details
     * @return the updated CategoryEntity, or 401 Unauthorized if the session is invalid
     */
    @PutMapping("/update/{categoryId}")
    public ResponseEntity<CategoryEntity> updateCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable long categoryId,
            @Valid @RequestBody CategoryUpdateDTO dto
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        CategoryEntity updated = categoryService.update(categoryId, dto, userId);
        return ResponseEntity.ok(updated);
    }

    /**
     * Creates a new category for the authenticated user.
     *
     * @param cookie the session cookie for authentication
     * @param dto    the data transfer object containing the new category's name
     * @return the created CategoryEntity with status 201 Created, or 401 Unauthorized
     */
    @PostMapping("/create")
    public ResponseEntity<CategoryEntity> createCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody CategoryCreateDTO dto
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        CategoryEntity created = categoryService.create(dto.getName(), userId);
        return ResponseEntity.status(201).body(created);
    }

    /**
     * Deletes a specific category belonging to the authenticated user.
     *
     * @param cookie     the session cookie for authentication
     * @param categoryId the ID of the category to delete
     * @return 204 No Content on success, or 401 Unauthorized
     */
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable long categoryId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        categoryService.delete(categoryId, userId);
        return ResponseEntity.noContent().build();

    }
}