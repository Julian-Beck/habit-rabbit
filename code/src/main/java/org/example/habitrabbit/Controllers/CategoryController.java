package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/category")
public class CategoryController {
    private final CategoryService categoryService;
    private final UserService userService;

    public CategoryController(UserService userService, CategoryService categoryService) {
        this.userService = userService;
        this.categoryService = categoryService;
    }

    // GET /api/users/{userId}/categories
    @GetMapping("/{userId}/categories")
    public ResponseEntity<Set<CategoryEntity>> getAllCategoriesForUser(@PathVariable Long userId) {
        Set<CategoryEntity> categories = categoryService.getAllCategoriesForUser(userId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryEntity> getCategoryById(@PathVariable long id) {
        return categoryService.findCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CategoryEntity> updateCategory(@PathVariable long id, @Valid @RequestBody CategoryUpdateDTO dto) {
        CategoryEntity updated = categoryService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    //von Ronaldo
    @PostMapping("/create")
    public ResponseEntity<CategoryEntity> createCategory(@Valid @RequestBody CategoryCreateDTO dto) {

        UserEntity user = userService.findUserById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        CategoryEntity created = categoryService.create(dto, user);

        return ResponseEntity.ok(created);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable long id) {

        categoryService.delete(id);

        return ResponseEntity.ok("Category deleted successfully");
    }


}
