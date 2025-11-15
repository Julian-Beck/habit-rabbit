package org.example.habitrabbit.Controllers;



@RestController
@RequestMapping("/api/users")
// End-points
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // GET /api/users/{userId}/habits
    @GetMapping("/{userId}/habits")
    public ResponseEntity<List<HabitDTO>> getAllHabitsForUser(@PathVariable Long userId) {
        List<HabitDTO> habits = userService.getAllHabitsForUser(userId);
        return ResponseEntity.ok(habits);
    }

    // GET /api/users/{userId}/categories
    @GetMapping("/{userId}/categories")
    public ResponseEntity<Set<String>> getAllCategoriesForUser(@PathVariable Long userId) {
        Set<String> categories = userService.getAllCategoriesForUser(userId);
        return ResponseEntity.ok(categories);
    }
}
