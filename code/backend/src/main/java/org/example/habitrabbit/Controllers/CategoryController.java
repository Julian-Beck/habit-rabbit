package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.CookieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * REST controller for managing habit categories.
 *
 * <p>
 * Provides endpoints for creating, retrieving, updating, and deleting
 * categories belonging to the authenticated user.
 * Authentication is handled via a session cookie.
 * </p>
 */
@RestController
@RequestMapping("/api/category")
@Validated
public class CategoryController {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);

    private final CategoryService categoryService;
    private final CookieService cookieService;

    /**
     * Creates a new {@link CategoryController}.
     *
     * @param categoryService service responsible for category business logic
     * @param cookieService   service used to validate the session cookie and resolve the user id
     */
    public CategoryController(CategoryService categoryService, CookieService cookieService) {
        this.categoryService = categoryService;
        this.cookieService = cookieService;
    }

    /**
     * Retrieves all categories for the authenticated user.
     *
     * @param cookie the session cookie for authentication
     * @return HTTP 200 OK with the set of categories owned by the user
     * @throws UnauthorizedException if the session cookie is missing or invalid
     */
    @GetMapping("/all")
    public ResponseEntity<Set<CategoryEntity>> getAllCategoriesForUser(
            @RequestHeader(HttpHeaders.COOKIE) String cookie
    ) {
        long userId = cookieService.requireUserId(cookie);

        log.debug("GET /api/category/all userId={}", userId);

        Set<CategoryEntity> categories = categoryService.getAllCategoriesForUser(userId);
        return ResponseEntity.ok(categories);
    }

    /**
     * Retrieves a specific category by its id.
     *
     * <p>
     * Ensures that the requesting user is the owner of the category.
     * </p>
     *
     * @param cookie     the session cookie for authentication
     * @param categoryId the id of the category to retrieve
     * @return HTTP 200 OK with the requested category
     * @throws UnauthorizedException if the session is invalid
     * @throws ForbiddenException    if the user is not the owner of the category
     * @throws NotFoundException     if the category does not exist
     */
    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryEntity> getCategoryById(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) Long categoryId
    ) {
        long userId = cookieService.requireUserId(cookie);

        log.debug("GET /api/category/{} userId={}", categoryId, userId);

        CategoryEntity result = categoryService.getByIdForOwner(categoryId, userId);
        return ResponseEntity.ok(result);
    }

    /**
     * Updates an existing category owned by the authenticated user.
     *
     * @param cookie     the session cookie for authentication
     * @param categoryId the id of the category to update
     * @param dto        object containing the updated values
     * @return HTTP 200 OK with the updated category
     * @throws UnauthorizedException if the session is invalid
     * @throws ForbiddenException    if the user is not the owner of the category
     * @throws NotFoundException     if the category does not exist
     */
    @PutMapping("/update/{categoryId}")
    public ResponseEntity<CategoryEntity> updateCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) long categoryId,
            @Valid @RequestBody CategoryUpdateDTO dto
    ) {
        long userId = cookieService.requireUserId(cookie);

        log.info("PUT /api/category/update/{} userId={}", categoryId, userId);

        CategoryEntity updated = categoryService.update(categoryId, dto, userId);
        return ResponseEntity.ok(updated);
    }

    /**
     * Creates a new category for the authenticated user.
     *
     * @param cookie the session cookie for authentication
     * @param dto    object containing the new category data
     * @return HTTP 201 Created with the newly created category
     * @throws UnauthorizedException if the session is invalid
     * @throws ConflictException     if a category with the same name already exists
     */
    @PostMapping("/create")
    public ResponseEntity<CategoryEntity> createCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody CategoryCreateDTO dto
    ) {
        long userId = cookieService.requireUserId(cookie);

        log.info("POST /api/category/create userId={}", userId);

        CategoryEntity created = categoryService.create(dto.getName(), userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Deletes a category owned by the authenticated user.
     *
     * @param cookie     the session cookie for authentication
     * @param categoryId the id of the category to delete
     * @return HTTP 204 No Content if deletion was successful
     * @throws UnauthorizedException if the session is invalid
     * @throws ForbiddenException    if the user is not the owner of the category
     * @throws NotFoundException     if the category does not exist
     */
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) long categoryId
    ) {
        long userId = cookieService.requireUserId(cookie);

        log.info("DELETE /api/category/{} userId={}", categoryId, userId);

        categoryService.delete(categoryId, userId);

        return ResponseEntity.noContent().build();
    }
}
