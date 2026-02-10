package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.HabitService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing habits.
 * Handles the creation, retrieval, and deletion of user-specific habits,
 * including filtering by category.
 */
@RestController
@RequestMapping("/api/habit")
public class HabitController {

    private final HabitService habitService;

    /**
     * Initializes the controller with the habit management service.
     *
     * @param habitService the service responsible for habit business logic
     */
    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    /**
     * Creates a new habit for the authenticated user.
     *
     * @param cookie the session cookie used to authenticate the user
     * @param dto    the data transfer object containing habit details (name, frequency, etc.)
     * @return the created HabitEntity with status 201 Created, or 401 Unauthorized
     */
    @PostMapping("/create")
    public ResponseEntity<HabitEntity> create(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody HabitCreateDTO dto
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        HabitEntity created = habitService.create(userId, dto);
        return ResponseEntity.status(201).body(created);
    }

    /**
     * Retrieves a specific habit by its unique ID.
     * Access is only granted if the authenticated user is the owner of the habit.
     *
     * @param cookie  the session cookie for authentication
     * @param habitId the ID of the habit to retrieve
     * @return the HabitEntity, or 401 Unauthorized if the session is invalid
     */
    @GetMapping("/{habitId}")
    public ResponseEntity<HabitEntity> getById(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long habitId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(habitService.getByIdForOwner(habitId, userId));
    }

    /**
     * Retrieves all habits associated with the authenticated user.
     *
     * @param cookie the session cookie for authentication
     * @return a list of all habits for the user, or 401 Unauthorized; returns an empty list with status 200 if none exist
     */
    @GetMapping("/all")
    public ResponseEntity<List<HabitEntity>> getAll(
            @RequestHeader(HttpHeaders.COOKIE) String cookie
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        // wichtig: 200 auch wenn leer
        return ResponseEntity.ok(habitService.getAllForUser(userId));
    }

    /**
     * Retrieves all habits belonging to a specific category for the authenticated user.
     *
     * @param cookie     the session cookie for authentication
     * @param categoryId the ID of the category to filter by
     * @return a list of filtered habits, or 401 Unauthorized
     */
    @GetMapping("/all/by-category/{categoryId}")
    public ResponseEntity<List<HabitEntity>> getAllByCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long categoryId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        return ResponseEntity.ok(habitService.getAllForUserByCategory(userId, categoryId));
    }

    /**
     * Deletes a specific habit.
     * Ownership is verified before deletion to prevent unauthorized access.
     *
     * @param cookie  the session cookie for authentication
     * @param habitId the ID of the habit to delete
     * @return 204 No Content on success, or 401 Unauthorized
     */
    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> delete(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable Long habitId
    ) {
        long userId = CookieService.getInstance().getUserIdIfActive(cookie);
        if (userId == -1L) return ResponseEntity.status(401).build();

        habitService.delete(habitId, userId);
        return ResponseEntity.noContent().build();
    }
}
