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

    // GET /api/users/{userId}/categories
    @GetMapping("/all")
    public ResponseEntity<Set<CategoryEntity>> getAllCategoriesForUser(@RequestHeader(HttpHeaders.COOKIE) String cookie) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) {
            throw new RuntimeException("Cookie not found");
        }
        Set<CategoryEntity> categories = categoryService.getAllCategoriesForUser(userId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryEntity> getCategoryById(@RequestHeader(HttpHeaders.COOKIE) String cookie, @PathVariable long categoryId) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1) {
            throw new RuntimeException("User not found");
        }
        return categoryService.findCategoryById(categoryId).filter(c -> c.getUser().getId().equals(userId))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/update/{categoryId}")
    public ResponseEntity<CategoryEntity> updateCategory(@RequestHeader(HttpHeaders.COOKIE) String cookie, @PathVariable long categoryId, @Valid @RequestBody CategoryUpdateDTO dto) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);

        if (userId==-1L) {
            throw new RuntimeException("Cookie not found");
        }

        CategoryEntity updated = categoryService.update(categoryId, dto, userId);
        return ResponseEntity.ok(updated);
    }

    //von Ronaldo
    @PostMapping("/create")
    public ResponseEntity<CategoryEntity> createCategory(@RequestHeader(HttpHeaders.COOKIE) String cookie, @Valid @RequestBody CategoryCreateDTO dto) {
        if (dto.getName().isEmpty()) { throw new RuntimeException("no empty category allowed"); }

        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId==-1L) {
            throw new RuntimeException("Cookie not found");
        }

        CategoryEntity created = categoryService.create(dto.getName(), userId);

        return ResponseEntity.ok(created);
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<CategoryEntity> deleteCategory(@PathVariable long categoryId) {
        CategoryEntity deleted = categoryService.delete(categoryId);

        if (deleted == null) {
            throw new RuntimeException("Deletion failed");
        }

        return ResponseEntity.ok(deleted);
    }

}
