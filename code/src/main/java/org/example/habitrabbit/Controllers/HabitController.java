package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.HabitService;
import org.example.habitrabbit.Services.UserService;
import org.hibernate.validator.constraints.ParameterScriptAssert;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/habit")
public class HabitController {

    private final HabitService habitService;
    private final UserService userService;

    public HabitController(HabitService habitService, UserService userService) {
        this.habitService = habitService;
        this.userService = userService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createHabit(@RequestBody HabitCreateDTO dto) {
        if (dto.getName() == null || dto.getDescription() == null || dto.getUser() == null) {
            return ResponseEntity.badRequest().body("All input fields are required.");
        }

        HabitEntity habit = new HabitEntity();
        habit.setName(dto.getName());
        habit.setDescription(dto.getDescription());
        // habit.setUser(new UserEntity("julian", "julianpassword", "i am juilan"));
        habit.setUser(userService.findUserByUsername(dto.getUser()).get());

        habitService.saveHabit(habit);

        return ResponseEntity.ok("Habit created successfully!" +  habit.getId());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HabitEntity> getHabitById(@PathVariable Long id) {
        return habitService.findHabitById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());

    }
}
