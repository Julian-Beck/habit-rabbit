package org.example.habitrabbit.Controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

// End-points

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    private final ObjectMapper objectMapper;

    public UserController(UserService userService) {
        this.userService = userService;
        this.objectMapper = new ObjectMapper();
    }

    @PostMapping("/register")
    public ResponseEntity<UserEntity> registerUser(@RequestBody UserRegisterDTO dto) {

        UserEntity user = userService.createUserIfUnique(dto);
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/delete")
    public ResponseEntity<UserEntity> deleteUser(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody UserLoginDTO dto) {
        Long userId = userService.tryLogin(dto.getName(), dto.getPassword());
        if (userId!=null) {
            UserEntity deletedUser = userService.deleteUserIfExist(userId);
            CookieService.getInstance().deleteCookie(cookie);
            return  ResponseEntity.ok(deletedUser);
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserLoginDTO dto) {
        Long userId = userService.tryLogin(dto.getName(), dto.getPassword());
        if (userId != null) {
            String cookie = CookieService.getInstance().createCookie(userId);
            return ResponseEntity.ok().header("Set-Cookie", cookie).body("Logged in successfully!");
        }
        return ResponseEntity.badRequest().body("Invalid username or password!");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader(HttpHeaders.COOKIE) String cookie) {
        if (CookieService.getInstance().deleteCookie(cookie.replaceAll("=", ""))) {
            return ResponseEntity.ok("Logged out successfully!");
        }
        return ResponseEntity.badRequest().body("Cookie not found!");
    }

    @PostMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody UpdatePasswordDTO dto) {
        Long userId = CookieService.getInstance().getUserIdFromCookie(cookie.replaceAll("=", ""));
        if(userId!=null && userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword())) {
            return ResponseEntity.ok("Password updated successfully!");
        }
        return ResponseEntity.badRequest().body("Invalid username/cookie or password!");
    }

    @PostMapping("/update")
    public ResponseEntity<String> update(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody UserUpdateDTO dto) {
        Long userId = CookieService.getInstance().getUserIdFromCookie(cookie.replaceAll("=", ""));
        if(userId != null) {
            UserEntity updatedUser = userService.updateUser(userId, dto);
            if (updatedUser != null){
                return ResponseEntity.ok("User updated successfully!" + updatedUser);
            }
        }
        return ResponseEntity.badRequest().body("Invalid username/cookie or password!");
    }
}
