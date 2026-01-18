package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.HabitService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/habit")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @PostMapping("/create")
    public ResponseEntity<HabitEntity> create(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody HabitCreateDTO dto
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        HabitEntity created = habitService.create(userId, dto);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping("/{habitId}")
    public ResponseEntity<HabitEntity> getById(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long habitId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(habitService.getByIdForOwner(habitId, userId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<HabitEntity>> getAll(
            @RequestHeader(HttpHeaders.COOKIE) String cookie
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        // wichtig: 200 auch wenn leer
        return ResponseEntity.ok(habitService.getAllForUser(userId));
    }

    // optional: direktes Filtern nach category
    @GetMapping("/all/by-category/{categoryId}")
    public ResponseEntity<List<HabitEntity>> getAllByCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long categoryId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(habitService.getAllForUserByCategory(userId, categoryId));
    }

    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> delete(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long habitId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        habitService.delete(habitId, userId);
        return ResponseEntity.noContent().build();
    }
}
