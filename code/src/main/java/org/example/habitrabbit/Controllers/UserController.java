package org.example.habitrabbit.Controllers;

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
    public ResponseEntity<String> registerUser(@RequestBody UserRegisterDTO dto) {

        UserEntity user = userService.createUserIfUnique(dto);
        if (user != null) {
            return ResponseEntity.ok("User registered successfully!" +  user);
        }
        return ResponseEntity.badRequest().body("Username already exists!");
    }

    @PostMapping("/delete")
    public ResponseEntity<String> deleteUser(@RequestBody UserLoginDTO dto) {
        if (userService.tryLogin(dto.getName(), dto.getPassword())) {
            UserEntity deletedUser = userService.deleteUserIfExist(dto.getName());
            // CookieService.getInstance().deleteCookie(dto.getCookie);
            return  ResponseEntity.ok("User deleted successfully! " +   deletedUser.getName());
        }
        return ResponseEntity.badRequest().body("Invalid username or password!");
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserLoginDTO dto) {
        if (userService.tryLogin(dto.getName(), dto.getPassword())) {
            String cookie = CookieService.getInstance().createCookie(dto.getName());
            return ResponseEntity.ok().header("Set-Cookie", cookie).body("Logged in successfully!");
        }
        return ResponseEntity.badRequest().body("Invalid username or password!");
    }

    @PostMapping("/logout/")
    public ResponseEntity<String> logout(@CookieValue(value = "cookie", defaultValue = "Not Set") String cookie) {
        if (CookieService.getInstance().deleteCookie(cookie)) {
            return ResponseEntity.ok("Logged out successfully!");
        }
        return ResponseEntity.badRequest().body("Cookie not found!");
    }

    @PostMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(@CookieValue(value = "cookie", defaultValue = "Not Set") String cookie, @RequestBody UpdatePasswordDTO dto) {
        String username = CookieService.getInstance().getUsernameFromCookie(cookie);
        if(!username.isEmpty() && userService.updatePassword(username, dto.getOldPassword(), dto.getNewPassword())) {
            return ResponseEntity.ok("Password updated successfully!");
        }
        return ResponseEntity.badRequest().body("Invalid username/cookie or password!");
    }

    @PostMapping("/update")
    public ResponseEntity<String> update(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody UserUpdateDTO dto) {
        String username = CookieService.getInstance().getUsernameFromCookie(cookie.replaceAll("=", ""));
        if(!username.isEmpty()) {
            Optional<UserEntity> user = userService.findUserByUsername(username);
            if(user.isPresent()) {
                user.get().setDescription(dto.getDescription());
                userService.updateUser(user.get());
                return ResponseEntity.ok("User updated successfully!");
            }
        }
        return ResponseEntity.badRequest().body("Invalid username/cookie or password!");
    }
}
