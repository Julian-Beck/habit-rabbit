package org.example.habitrabbit.Controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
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
    public ResponseEntity<HabitEntity> createHabit(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody HabitCreateDTO dto
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).<HabitEntity>build();

        HabitEntity created = habitService.create(userId, dto);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{habitId}")
    public ResponseEntity<HabitEntity> getHabitById(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long habitId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).<HabitEntity>build();

        HabitEntity habit = habitService.getByIdForOwner(habitId, userId);
        return ResponseEntity.ok(habit);
    }

    // GET /api/users/{userId}/habits
    @GetMapping("/all")
    public ResponseEntity<List<HabitEntity>> getAllHabits(
            @RequestHeader(HttpHeaders.COOKIE) String cookie
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).<List<HabitEntity>>build();

        return ResponseEntity.ok(habitService.getAllForUser(userId)); // 200 auch wenn empty
    }

    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> deleteHabit(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long habitId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        habitService.delete(habitId, userId);
        return ResponseEntity.noContent().build();
    }
}
