package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.LoginDTO;
import org.example.habitrabbit.DTOs.RegisterDTO;
import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UpdateUserDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;


@RestController
@RequestMapping("/api/users")
// End-points

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody RegisterDTO dto) {
        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(dto.getPassword());
        user.setDescription(dto.getDescription());

        if (userService.saveUserIfUnique(user)) {
            return ResponseEntity.ok("User registered successfully!" +  user.getUsername());
        }
        return ResponseEntity.badRequest().body("Username already exists!");
    }

    @PostMapping("/delete")
    public ResponseEntity<String> deleteUser(@RequestBody LoginDTO dto) {
        if (userService.tryLogin(dto.getUsername(), dto.getPassword())) {
            userService.deleteUserIfExist(dto.getUsername());
            return  ResponseEntity.ok("User deleted successfully!");
        }
        return ResponseEntity.badRequest().body("Invalid username or password!");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginDTO dto) {
        if (userService.tryLogin(dto.getUsername(), dto.getPassword())) {
            return ResponseEntity.ok("Logged in successfully! " + CookieService.getInstance().createCookie(dto.getUsername()));
        }
        return ResponseEntity.badRequest().body("Invalid username or password!");
    }

    @PostMapping("/logout/{cookie}")
    public ResponseEntity<String> logout(@PathVariable String cookie) {
        if (CookieService.getInstance().deleteCookie(cookie)) {
            return ResponseEntity.ok("Logged out successfully!");
        }
        return ResponseEntity.badRequest().body("Cookie not found!");
    }

    @PostMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(@RequestBody UpdatePasswordDTO dto) {
        String username = CookieService.getInstance().getUsernameFromCookie(dto.getCookie());
        if(!username.isEmpty() && userService.updatePassword(username, dto.getOldPassword(), dto.getNewPassword())) {
            return ResponseEntity.ok("Password updated successfully!");
        }
        return ResponseEntity.badRequest().body("Invalid username/cookie or password!");
    }

    @PostMapping("/update")
    public ResponseEntity<String> update(@RequestBody UpdateUserDTO dto) {
        String username = CookieService.getInstance().getUsernameFromCookie(dto.getCookie());
        if(!username.isEmpty()) {
            Optional<UserEntity> user = userService.findUserByUsername(username);
            if(user.isPresent()) {
                user.get().setDescription(dto.getDescription());
                userService.updateUser(user.get());
                return ResponseEntity.ok("Password updated successfully!");
            }
        }
        return ResponseEntity.badRequest().body("Invalid username/cookie or password!");
    }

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
