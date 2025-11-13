package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.LoginDTO;
import org.example.habitrabbit.DTOs.RegisterDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

        userService.saveUser(user);

        return ResponseEntity.ok("User registered successfully!" +  user.getUsername());
    }


}
