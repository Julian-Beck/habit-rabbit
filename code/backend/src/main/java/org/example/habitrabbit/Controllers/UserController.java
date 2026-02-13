package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for user management and authentication.
 * Provides endpoints for registration, login/logout, account deletion, and profile updates.
 * <p>
 * Authentication is handled via a session cookie; the user id is derived by {@link CookieService}.
 * Business rules and error handling are delegated to {@link UserService} (throws domain exceptions
 * mapped by the global exception handler).
 * </p>
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    /**
     * Creates a new {@code UserController}.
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
     * @return {@code 201 Created} with the created user (password masked)
     * @throws org.example.habitrabbit.Exceptions.ValidationException if username/password are invalid
     * @throws org.example.habitrabbit.Exceptions.ConflictException if the username already exists
     * @throws org.example.habitrabbit.Exceptions.PersistenceException if persistence fails
     */
    @PostMapping("/register")
    public ResponseEntity<UserEntity> registerUser(@RequestBody UserRegisterDTO dto) {
        UserEntity user = userService.createUserIfUnique(dto);
        user.setPasswordHash("***");
        return ResponseEntity.status(201).body(user);
    }

    /**
     * Deletes the currently authenticated user's account after confirming the password.
     *
     * @param cookieHeader the HTTP {@code Cookie} header containing the session cookie
     * @param dto login credentials used for confirmation (password)
     * @return {@code 200 OK} with a success message
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.ValidationException if the request body/password is invalid
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the password confirmation fails
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the user does not exist
     * @throws org.example.habitrabbit.Exceptions.PersistenceException if deletion fails
     */
    @DeleteMapping("")
    public ResponseEntity<String> deleteUser(
            @RequestHeader(HttpHeaders.COOKIE) String cookieHeader,
            @RequestBody UserLoginDTO dto
    ) {
        long userId = CookieService.getInstance().requireUserId(cookieHeader);

        userService.deleteUserWithPasswordConfirmation(userId, dto.getPassword());

        CookieService.getInstance().deleteCookie(cookieHeader);
        return ResponseEntity.ok("Deleted successfully!");
    }

    /**
     * Authenticates a user and establishes a session by returning a {@code Set-Cookie} header.
     *
     * @param dto login credentials
     * @return {@code 200 OK} with a {@code Set-Cookie} header and a success message
     * @throws org.example.habitrabbit.Exceptions.ValidationException if username/password are invalid
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if credentials are invalid
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserLoginDTO dto) {
        long userId = userService.tryLogin(dto.getUsername(), dto.getPassword());

        String cookie = CookieService.getInstance().createCookie(userId);
        String cookieConfig = CookieService.getInstance().getCookieConfiguration(cookie, "/api/", false);

        return ResponseEntity.ok()
                .header("Set-Cookie", cookieConfig)
                .body("{\"content\":\"Login successful!\"}");
    }

    /**
     * Logs out the user by invalidating the session cookie.
     *
     * @param cookieHeader the HTTP {@code Cookie} header containing the session cookie
     * @return {@code 200 OK} with a success message
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {
        CookieService.getInstance().deleteCookie(cookieHeader);
        return ResponseEntity.ok("Logged out successfully!");
    }

    /**
     * Updates the password for the authenticated user.
     *
     * @param cookie the HTTP {@code Cookie} header containing the session cookie
     * @param dto the password update details (old and new password)
     * @return {@code 200 OK} with a success message
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.ValidationException if the new password is invalid
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the user does not exist
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the old password does not match
     * @throws org.example.habitrabbit.Exceptions.PersistenceException if persistence fails
     */
    @PutMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @RequestBody UpdatePasswordDTO dto
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);
        userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return ResponseEntity.ok("Password updated successfully!");
    }

    /**
     * Updates user profile information (e.g., description) for the authenticated user.
     *
     * @param cookie the HTTP {@code Cookie} header containing the session cookie
     * @param dto the user update data
     * @return {@code 200 OK} with the updated user (password masked)
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the user does not exist
     * @throws org.example.habitrabbit.Exceptions.PersistenceException if persistence fails
     */
    @PutMapping("/update")
    public ResponseEntity<UserEntity> update(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @RequestBody UserUpdateDTO dto
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        UserEntity updatedUser = userService.updateUser(userId, dto);
        updatedUser.setPasswordHash("***");

        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Retrieves the profile data of the currently authenticated user.
     * Also triggers an update of the user's login streak.
     *
     * @param cookieHeader the HTTP {@code Cookie} header containing the session cookie
     * @return {@code 200 OK} with the user profile (password masked)
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the user does not exist
     * @throws org.example.habitrabbit.Exceptions.PersistenceException if persistence fails
     */
    @GetMapping("")
    public ResponseEntity<UserEntity> getUser(@RequestHeader(HttpHeaders.COOKIE) String cookieHeader) {
        long userId = CookieService.getInstance().requireUserId(cookieHeader);

        UserEntity user = userService.updateStreakWhenAppOpen(userId);
        user.setPasswordHash("***");

        return ResponseEntity.ok(user);
    }

    /**
     * Retrieves a list of all users in the system.
     *
     * @return {@code 200 OK} with all users (may be empty)
     */
    @GetMapping("/all")
    public ResponseEntity<List<UserEntity>> getAllUsers() {
        List<UserEntity> users = userService.findAllUser();
        return ResponseEntity.ok(users);
    }
}
