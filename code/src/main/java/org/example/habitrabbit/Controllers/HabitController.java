package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.HabitService;
import org.example.habitrabbit.Services.UserService;
import org.hibernate.validator.constraints.ParameterScriptAssert;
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
    public ResponseEntity<String> createHabit(@RequestBody HabitCreateDTO dto) {
        if (dto.getName() == null || dto.getDescription() == null) {
            return ResponseEntity.badRequest().body("All input fields are required.");
        }

        HabitEntity createdHabit = habitService.createHabitIfUnique(dto);
        if (createdHabit != null) {
            return ResponseEntity.ok("Habit created successfully!" +  createdHabit.getId());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/delete/{habitId}")
    public ResponseEntity<String> deleteHabit(@PathVariable Long habitId) {
        HabitEntity deletedHabit = habitService.deleteHabitIfExists(habitId);
        if (deletedHabit != null) {
            return ResponseEntity.ok("Habit deleted successfully!" + deletedHabit.getId());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{habitId}")
    public ResponseEntity<HabitEntity> getHabitById(@PathVariable("habitId") Long habitId) {
        return habitService.findHabitById(habitId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/users/{userId}/habits
    @GetMapping("/habits/{userId}")
    public ResponseEntity<List<HabitEntity>> getAllHabitsForUser(@PathVariable("userId") Long userId) {
        List<HabitEntity> habits = habitService.getAllHabitsForUser(userId);
        return ResponseEntity.ok(habits);
    }

}
