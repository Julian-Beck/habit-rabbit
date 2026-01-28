package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST controller for user management and authentication.
 * Handles registration, login/logout, profile updates, and session validation.
 */
@Controller
@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    /**
     * Constructs the UserController with the required user service.
     *
     * @param userService the service handling user business logic
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Registers a new user in the system.
     *
     * @param dto the registration data transfer object
     * @return the created UserEntity (with masked password), or 400 Bad Request if the username is not unique
     */
    @PostMapping("/register")
    public ResponseEntity<UserEntity> registerUser(@RequestBody UserRegisterDTO dto) {
        UserEntity user = userService.createUserIfUnique(dto);
        if (user != null) {
            user.setPasswordHash("***");
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.badRequest().build();
    }

    /**
     * Deletes the currently authenticated user's account.
     * Requires valid login credentials for confirmation.
     *
     * @param cookieHeader the session cookie header
     * @param dto          login credentials for verification
     * @return a success message or 400 Bad Request if authentication fails
     */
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

    /**
     * Authenticates a user and establishes a session.
     *
     * @param dto login credentials
     * @return a success message with a Set-Cookie header, or 401 Unauthorized on invalid credentials
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserLoginDTO dto) {
        Long userId = userService.tryLogin(dto.getUsername(), dto.getPassword());
        if (userId != null) {
            String cookie = CookieService.getInstance().createCookie(userId);
            String cookieConfig = CookieService.getInstance().getCookieConfiguration(cookie, "/api/", false);
            return ResponseEntity.ok().header("Set-Cookie", cookieConfig).body("{\"content\":\"Login successful!\"}");
        }
        return ResponseEntity.status(401).body("{\"content\":\"Invalid username or password!\"}");
    }

    /**
     * Logs out the user by invalidating the session cookie.
     *
     * @param cookieHeader the session cookie to be deleted
     * @return a success message or BadRequest error message if the cookie was not found
     */
   @PostMapping("/logout")
   public ResponseEntity<String> logout(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {
       if (cookieHeader != null && CookieService.getInstance().deleteCookie(cookieHeader)) {
           return ResponseEntity.ok("Logged out successfully!");
       }
       return ResponseEntity.badRequest().body("Cookie not found!");
   }

    /**
     * Updates the password for the authenticated user.
     *
     * @param cookie the session cookie
     * @param dto    the password update details (old and new password)
     * @return a success message or 401 Unauthorized on invalid credentials
     */
    @PutMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(@RequestHeader(HttpHeaders.COOKIE) String cookie, @RequestBody UpdatePasswordDTO dto) {
        Long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if(userId!=null && userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword())) {
            return ResponseEntity.ok("Password updated successfully!");
        }
        return ResponseEntity.status(401).body("Invalid username/cookie or password!");
    }

    /**
     * Updates user profile information.
     *
     * @param cookie the session cookie
     * @param dto    the user update data
     * @return the updated UserEntity (with masked password), or 401 Unauthorized
     */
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
        return ResponseEntity.status(401).build();
    }

    /**
     * Retrieves the profile data of the currently authenticated user.
     * Also triggers an update of the user's habit streak.
     *
     * @param cookieHeader the session cookie header
     * @return the UserEntity, 401 Unauthorized if session is invalid, or 404 if user not found
     */
    @GetMapping("")
    public ResponseEntity<UserEntity> getUser(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {

        Long userId = CookieService.getInstance().getUserIdIfActive(cookieHeader);
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }

        UserEntity user = userService.updateStreakWhenAppOpen(userId);
        if (user == null) {
            return ResponseEntity.status(404).build();
        }

        user.setPasswordHash("***");

        return ResponseEntity.ok(user);
    }

    /**
     * Retrieves a list of all users in the system.
     *
     * @return a list of all users or 400 Bad Request if the list is empty
     */
    @GetMapping("/all")
    public ResponseEntity<List<UserEntity>> getAllUsers() {
        List<UserEntity> users = userService.findAllUser();
        if (!users.isEmpty()){
            return ResponseEntity.ok(users);
        }
        return ResponseEntity.badRequest().build();
    }
}
