package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Services.HabitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

//        if (habitService.findHabitByUsername(dto.getUsername()).isPresent()) {
//            return ResponseEntity.badRequest().body("Username already exists.");
//        }

        HabitEntity habit = new HabitEntity();
        habit.setName(dto.getName());
        habit.setDescription(dto.getDescription());

        habitService.saveHabit(habit);

        return ResponseEntity.ok("Habit created successfully!" +  habit.getHabitId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HabitEntity> getHabitById(@PathVariable Long id) {
        return habitService.findHabitById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
