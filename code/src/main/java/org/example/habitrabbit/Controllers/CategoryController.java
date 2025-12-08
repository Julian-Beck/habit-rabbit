package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import org.example.habitrabbit.DTOs.CreateCategoryDTO;
import org.example.habitrabbit.DTOs.UpdateCategoryDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category")

public class CategoryController {

    private final UserService userService;
    private final CategoryService categoryService;

    public CategoryController(UserService userService, CategoryService categoryService) {
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryEntity> getCategoryById(@PathVariable long id) {
        return categoryService.findCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CategoryEntity> updateCategory(@PathVariable long id, @Valid @RequestBody UpdateCategoryDTO dto) {
        CategoryEntity updated = categoryService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    //von Ronaldo
    @PostMapping("/create")
    public ResponseEntity<CategoryEntity> createCategory(@Valid @RequestBody CreateCategoryDTO dto) {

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
