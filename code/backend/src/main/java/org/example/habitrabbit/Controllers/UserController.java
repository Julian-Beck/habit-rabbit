package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for user management and authentication.
 * Handles registration, login/logout, profile updates, and session validation.
 */
@RestController
@RequestMapping("/api/user")
@Validated
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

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
     * @return the created UserEntity (with masked password)
     */
    @PostMapping("/register")
    public ResponseEntity<UserEntity> registerUser(@Valid @RequestBody UserRegisterDTO dto) {
        log.info("POST /api/user/register username={}", dto.getUsername());

        UserEntity user = userService.createUserIfUnique(dto);
        user.setPasswordHash("***");

        log.info("User registered: userId={}", user.getId());
        return ResponseEntity.status(201).body(user);
    }

    /**
     * Authenticates a user and establishes a session.
     *
     * @param dto login credentials
     * @return a success message with a Set-Cookie header
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody UserLoginDTO dto) {
        log.info("POST /api/user/login username={}", dto.getUsername());

        long userId = userService.tryLogin(dto.getUsername(), dto.getPassword());

        String cookie = CookieService.getInstance().createCookie(userId);
        String cookieConfig = CookieService.getInstance().getCookieConfiguration(cookie, "/api/", false);

        log.info("User login successful: userId={}", userId);

        return ResponseEntity.ok()
                .header("Set-Cookie", cookieConfig)
                .body("{\"content\":\"Login successful!\"}");
    }

    /**
     * Logs out the user by invalidating the session cookie.
     *
     * @param cookieHeader session cookie header
     * @return success message
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {
        long userId = CookieService.getInstance().requireUserId(cookieHeader);

        log.info("POST /api/user/logout userId={}", userId);

        CookieService.getInstance().deleteCookie(cookieHeader);

        log.info("User logged out: userId={}", userId);
        return ResponseEntity.ok("Logged out successfully!");
    }

    /**
     * Deletes the currently authenticated user's account.
     * Requires the user's password for confirmation.
     *
     * @param cookieHeader session cookie header
     * @param dto          password confirmation payload
     * @return success message
     */
    @DeleteMapping("")
    public ResponseEntity<String> deleteUser(
            @RequestHeader(HttpHeaders.COOKIE) String cookieHeader,
            @Valid @RequestBody UserLoginDTO dto
    ) {
        long userId = CookieService.getInstance().requireUserId(cookieHeader);

        log.info("DELETE /api/user userId={}", userId);

        userService.deleteUserWithPasswordConfirmation(userId, dto.getPassword());
        CookieService.getInstance().deleteCookie(cookieHeader);

        log.info("User deleted: userId={}", userId);

        return ResponseEntity.ok("Deleted successfully!");
    }

    /**
     * Updates the password for the authenticated user.
     *
     * @param cookie session cookie header
     * @param dto    old/new password payload
     * @return success message
     */
    @PutMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody UpdatePasswordDTO dto
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("PUT /api/user/updatePassword userId={}", userId);

        userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());

        log.info("Password updated: userId={}", userId);
        return ResponseEntity.ok("Password updated successfully!");
    }

    /**
     * Updates the authenticated user's profile.
     *
     * @param cookie session cookie header
     * @param dto    update payload
     * @return updated user (password masked)
     */
    @PutMapping("/update")
    public ResponseEntity<UserEntity> update(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody UserUpdateDTO dto
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("PUT /api/user/update userId={}", userId);

        UserEntity updatedUser = userService.updateUser(userId, dto);
        updatedUser.setPasswordHash("***");

        log.info("User updated: userId={}", userId);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Retrieves the authenticated user's profile data and updates their login streak.
     *
     * @param cookieHeader session cookie header
     * @return user (password masked)
     */
    @GetMapping("")
    public ResponseEntity<UserEntity> getUser(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {
        long userId = CookieService.getInstance().requireUserId(cookieHeader);

        log.info("GET /api/user userId={}", userId);

        UserEntity user = userService.updateStreakWhenAppOpen(userId);
        user.setPasswordHash("***");

        log.info("GET /api/user userId={} -> ok", userId);
        return ResponseEntity.ok(user);
    }

    /**
     * Retrieves a list of all users in the system.
     *
     * @return list of users (may be empty)
     */
    @GetMapping("/all")
    public ResponseEntity<List<UserEntity>> getAllUsers() {
        log.info("GET /api/user/all");

        List<UserEntity> users = userService.findAllUser();

        log.info("GET /api/user/all -> {} users", (users == null ? 0 : users.size()));
        return ResponseEntity.ok(users);
    }
}
