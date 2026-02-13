package org.example.habitrabbit.Controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.HabitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.example.habitrabbit.Exceptions.*;

import java.util.List;

/**
 * REST controller for managing habits.
 * <p>
 * Provides endpoints for creating, retrieving, listing, and deleting habits
 * belonging to the authenticated user. Supports filtering habits by category.
 * Authentication is handled via a session cookie.
 * </p>
 */
@RestController
@RequestMapping("/api/habit")
@Validated
public class HabitController {

    private static final Logger log = LoggerFactory.getLogger(HabitController.class);

    private final HabitService habitService;

    /**
     * Constructs a new HabitController with the required service.
     *
     * @param habitService the service responsible for habit business logic
     */
    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    /**
     * Creates a new habit for the authenticated user.
     *
     * @param cookie the session cookie used for authentication
     * @param dto    the request body containing habit details (name, frequency, category, etc.)
     * @return HTTP 201 Created with the created habit
     * @throws UnauthorizedException if the session is invalid
     * @throws ValidationException   if request data is invalid
     * @throws ConflictException     if a habit with the same name already exists for the user
     * @throws NotFoundException     if referenced category or user does not exist
     * @throws ForbiddenException    if the referenced category is not owned by the user
     */
    @PostMapping("/create")
    public ResponseEntity<HabitEntity> create(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @Valid @RequestBody HabitCreateDTO dto
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("POST /api/habit/create userId={}", userId);
        HabitEntity created = habitService.create(userId, dto);
        log.info("POST /api/habit/create userId={} -> created habitId={}", userId, created.getId());

        return ResponseEntity.status(201).body(created);
    }

    /**
     * Retrieves a specific habit by its ID.
     * Access is granted only if the authenticated user is the owner.
     *
     * @param cookie  the session cookie used for authentication
     * @param habitId the ID of the habit to retrieve
     * @return HTTP 200 OK with the requested habit
     * @throws UnauthorizedException if the session is invalid
     * @throws ValidationException   if the habitId is invalid
     * @throws NotFoundException     if the habit does not exist for the user
     */
    @GetMapping("/{habitId}")
    public ResponseEntity<HabitEntity> getById(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) Long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("GET /api/habit/{} userId={}", habitId, userId);
        HabitEntity habit = habitService.getByIdForOwner(habitId, userId);
        log.info("GET /api/habit/{} userId={} -> ok", habitId, userId);

        return ResponseEntity.ok(habit);
    }

    /**
     * Retrieves all habits of the authenticated user.
     * <p>
     * Returns HTTP 200 OK even if the user has no habits (empty list).
     * </p>
     *
     * @param cookie the session cookie used for authentication
     * @return HTTP 200 OK with a list of habits (possibly empty)
     * @throws UnauthorizedException if the session is invalid
     * @throws ValidationException   if the resolved userId is invalid
     */
    @GetMapping("/all")
    public ResponseEntity<List<HabitEntity>> getAll(
            @RequestHeader(HttpHeaders.COOKIE) String cookie
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("GET /api/habit/all userId={}", userId);
        List<HabitEntity> habits = habitService.getAllForUser(userId);
        log.info("GET /api/habit/all userId={} -> {} habits", userId, (habits == null ? 0 : habits.size()));

        return ResponseEntity.ok(habits);
    }

    /**
     * Retrieves all habits of the authenticated user filtered by category.
     *
     * @param cookie     the session cookie used for authentication
     * @param categoryId the category ID used for filtering
     * @return HTTP 200 OK with a list of habits in the given category (possibly empty)
     * @throws UnauthorizedException if the session is invalid
     * @throws ValidationException   if the categoryId is invalid
     * @throws NotFoundException     if the category does not exist
     * @throws ForbiddenException    if the category is not owned by the user
     */
    @GetMapping("/all/by-category/{categoryId}")
    public ResponseEntity<List<HabitEntity>> getAllByCategory(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) Long categoryId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("GET /api/habit/all/by-category/{} userId={}", categoryId, userId);
        List<HabitEntity> habits = habitService.getAllForUserByCategory(userId, categoryId);
        log.info("GET /api/habit/all/by-category/{} userId={} -> {} habits", categoryId, userId, (habits == null ? 0 : habits.size()));

        return ResponseEntity.ok(habits);
    }

    /**
     * Deletes a habit owned by the authenticated user.
     *
     * @param cookie  the session cookie used for authentication
     * @param habitId the ID of the habit to delete
     * @return HTTP 204 No Content if deletion was successful
     * @throws UnauthorizedException if the session is invalid
     * @throws ValidationException   if the habitId is invalid
     * @throws NotFoundException     if the habit does not exist for the user
     * @throws PersistenceException  if deleting the habit fails
     */
    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> delete(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) Long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("DELETE /api/habit/{} userId={}", habitId, userId);
        habitService.delete(habitId, userId);
        log.info("DELETE /api/habit/{} userId={} -> deleted", habitId, userId);

        return ResponseEntity.noContent().build();
    }
}
