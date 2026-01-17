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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// End-points

@Controller
@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserEntity> registerUser(@RequestBody UserRegisterDTO dto) {
        UserEntity user = userService.createUserIfUnique(dto);
        if (user != null) {
            user.setPasswordHash("***");
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.badRequest().build();
    }

    @DeleteMapping("")
    public ResponseEntity<String> deleteUser(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader, @RequestBody UserLoginDTO dto) {
        Long userId = userService.tryLogin(dto.getUsername(), dto.getPassword());
        if (userId!=null) {
            UserEntity deletedUser = userService.deleteUserIfExist(userId);

            CookieService.getInstance().deleteCookie(cookieHeader);
            if (deletedUser == null) {
                return ResponseEntity.badRequest().build();
            }
            return  ResponseEntity.ok("Deleted successfully!");
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserLoginDTO dto) {
        Long userId = userService.tryLogin(dto.getUsername(), dto.getPassword());
        if (userId != null) {
            String cookie = CookieService.getInstance().createCookie(userId);
            String cookieConfig = CookieService.getInstance().getCookieConfiguration(cookie, "/api/", false);
            return ResponseEntity.ok().header("Set-Cookie", cookieConfig).body("{\"content\":\"Login successful!\"}");
        }
        return ResponseEntity.badRequest().body("{\"content\":\"Invalid username or password!\"}");
    }

   @PostMapping("/logout")
   public ResponseEntity<String> logout(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {
       String cookieValue = CookieService.getInstance().getCookieValue(cookieHeader, "habitrabbit");

       if (cookieValue != null && CookieService.getInstance().deleteCookie(cookieValue)) {
           return ResponseEntity.ok("Logged out successfully!");
       }
       return ResponseEntity.badRequest().body("Cookie not found!");
   }

    @PutMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody UpdatePasswordDTO dto) {
        Long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if(userId!=null && userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword())) {
            return ResponseEntity.ok("Password updated successfully!");
        }
        return ResponseEntity.badRequest().body("Invalid username/cookie or password!");
    }

    @PutMapping("/update")
    public ResponseEntity<UserEntity> update(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody UserUpdateDTO dto) {
        Long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if(userId != null) {
            UserEntity updatedUser = userService.updateUser(userId, dto);
            if (updatedUser != null){
                updatedUser.setPasswordHash("***");
                return ResponseEntity.ok(updatedUser);
            }
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("")
    public ResponseEntity<UserEntity> getUser(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {

        // authentication / session prüfen
        Long userId = CookieService.getInstance().getUserIdIfActive(cookieHeader);
        if (userId == null) {
            return ResponseEntity.status(401).build(); //401 Unauthorized
        }

        //  Streak aktualisieren + User laden
        UserEntity user = userService.updateStreakWhenAppOpen(userId);
        if (user == null) {
            return ResponseEntity.status(404).build(); //404 Not Found
        }

        //  passwort hash entfernen
        user.setPasswordHash("***");

        return ResponseEntity.ok(user);
    }


    @GetMapping("/all")
    public ResponseEntity<List<UserEntity>> getAllUsers() {
        List<UserEntity> users = userService.findAllUser();
        if (!users.isEmpty()){
            return ResponseEntity.ok(users);
        }
        return ResponseEntity.badRequest().build();
    }
}
