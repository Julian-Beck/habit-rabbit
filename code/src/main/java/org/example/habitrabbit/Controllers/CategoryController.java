package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/category")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/all")
    public ResponseEntity<Set<CategoryEntity>> getAllCategoriesForUser(
            @RequestHeader(HttpHeaders.COOKIE) String cookie
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        Set<CategoryEntity> categories = categoryService.getAllCategoriesForUser(userId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryEntity> getCategoryById(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long categoryId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).<CategoryEntity>build();

        return categoryService.findCategoryById(categoryId)
                .map(category -> {
                    if (category.getUser() == null || !category.getUser().getId().equals(userId)) {

                        return ResponseEntity.status(403).<CategoryEntity>build();
                    }
                    return ResponseEntity.ok(category);
                })
                .orElseGet(() -> ResponseEntity.status(404).<CategoryEntity>build());
    }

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

    @PostMapping("/create")
    public ResponseEntity<CategoryEntity> createCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody CategoryCreateDTO dto
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        if (dto.getName() == null || dto.getName().trim().isBlank())
            return ResponseEntity.badRequest().build();

        CategoryEntity created = categoryService.create(dto.getName(), userId);
        return ResponseEntity.ok(created);
    }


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