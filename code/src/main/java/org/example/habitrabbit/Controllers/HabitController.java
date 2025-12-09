package org.example.habitrabbit.Controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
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
    public ResponseEntity<HabitEntity> createHabit(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody HabitCreateDTO dto) {
        ResponseEntity<HabitEntity> fail = ResponseEntity.badRequest().build();
        if (dto.getName() == null || dto.getDescription() == null) {
            return fail;
        }
        Long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId==null) { return fail; }

        HabitEntity createdHabit = habitService.createHabitIfUnique(userId, dto);
        if (createdHabit != null) {
            return ResponseEntity.ok(createdHabit);
        }
        return fail;
    }

    @PostMapping("/delete/{habitId}")
    public ResponseEntity<String> deleteHabit(@RequestHeader(HttpHeaders.COOKIE) String cookie, @PathVariable Long habitId) {
        Long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId != null) {
            HabitEntity deletedHabit = habitService.deleteHabitIfExists(habitId);
            if (deletedHabit != null) {
                return ResponseEntity.ok("Habit deleted successfully!" + deletedHabit.getId());
            }
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{habitId}")
    public ResponseEntity<HabitEntity> getHabitById(@RequestHeader(HttpHeaders.COOKIE) String cookie, @PathVariable("habitId") Long habitId) {
        Long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId != null) {
            HabitEntity habitEntity = habitService.getHabitIfOwner(habitId, userId);
            if (habitEntity!=null) return ResponseEntity.ok(habitEntity);
        }
        return ResponseEntity.notFound().build();
    }

    // GET /api/users/{userId}/habits
    @GetMapping("/all")
    public ResponseEntity<List<HabitEntity>> getAllHabitsForUser(@RequestHeader(HttpHeaders.COOKIE) String cookie) {
        Long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId==null) { return ResponseEntity.notFound().build(); }

        List<HabitEntity> habits = habitService.getAllHabitsForUser(userId);
        if  (habits == null || habits.isEmpty()) { return ResponseEntity.notFound().build(); }
        return ResponseEntity.ok(habits);
    }

}
