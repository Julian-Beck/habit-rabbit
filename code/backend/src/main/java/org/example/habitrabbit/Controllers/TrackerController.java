package org.example.habitrabbit.Controllers;

import jakarta.validation.constraints.Min;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.TrackerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST controller for managing habit tracking progress.
 * Provides endpoints to mark habits as done/undone and to query tracking status and totals.
 * <p>
 * Authentication is handled via a session cookie; the user id is derived by {@link CookieService}.
 * Business rules and error handling are delegated to {@link TrackerService} (throws domain exceptions
 * mapped by the global exception handler).
 * </p>
 */
@RestController
@RequestMapping("/api/tracker")
@Validated
public class TrackerController {

    private static final Logger log = LoggerFactory.getLogger(TrackerController.class);

    private final TrackerService trackerService;

    /**
     * Creates a new {@code TrackerController}.
     *
     * @param trackerService the service containing business logic for habit progress
     */
    public TrackerController(TrackerService trackerService) {
        this.trackerService = trackerService;
    }

    /**
     * Marks a habit as completed for today for the authenticated user.
     *
     * @param cookie the HTTP {@code Cookie} header containing the session cookie
     * @param habitId the id of the habit to mark as done
     * @return {@code 201 Created} with a human-readable success message
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the habit does not exist
     * @throws org.example.habitrabbit.Exceptions.ForbiddenException if the habit does not belong to the user
     * @throws org.example.habitrabbit.Exceptions.ConflictException if the habit is already marked as done today
     */
    @PostMapping("/done/{habitId}")
    public ResponseEntity<String> markHabitAsDoneForToday(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("POST /api/tracker/done/{} userId={}", habitId, userId);
        TrackerEntity tracker = trackerService.markHabitAsDone(habitId, userId, LocalDate.now());
        log.info("POST /api/tracker/done/{} userId={} -> created trackerId={}", habitId, userId, tracker.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Habit " + tracker.getHabit().getName() + " marked as done for today");
    }

    /**
     * Reverts today's completion status of a habit for the authenticated user.
     *
     * @param cookie the HTTP {@code Cookie} header containing the session cookie
     * @param habitId the id of the habit to unmark for today
     * @return {@code 200 OK} with a human-readable success message
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the habit does not exist
     * @throws org.example.habitrabbit.Exceptions.ForbiddenException if the habit does not belong to the user
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if no "done" entry exists for today
     */
    @PostMapping("/undo/{habitId}")
    public ResponseEntity<String> markHabitAsNotDoneForToday(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("POST /api/tracker/undo/{} userId={}", habitId, userId);
        trackerService.markHabitAsNotDone(habitId, userId, LocalDate.now());
        log.info("POST /api/tracker/undo/{} userId={} -> ok", habitId, userId);

        return ResponseEntity.ok("Habit " + habitId + " is now not marked anymore");
    }

    /**
     * Returns the total number of completed (done) entries for the authenticated user.
     *
     * @param cookieHeader the HTTP {@code Cookie} header containing the session cookie
     * @return {@code 200 OK} with the total done-entry count
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the user does not exist
     */
    @GetMapping("/done/count")
    public ResponseEntity<Long> getTotalDoneCount(
            @RequestHeader(HttpHeaders.COOKIE) String cookieHeader
    ) {
        long userId = CookieService.getInstance().requireUserId(cookieHeader);

        log.info("GET /api/tracker/done/count userId={}", userId);
        long total = trackerService.countAllDoneEntriesForUser(userId);
        log.info("GET /api/tracker/done/count userId={} -> {}", userId, total);

        return ResponseEntity.ok(total);
    }

    /**
     * Checks whether a habit is marked as done today for the authenticated user.
     *
     * @param cookie the HTTP {@code Cookie} header containing the session cookie
     * @param habitId the id of the habit to check
     * @return {@code 200 OK} with {@code true} if done today, otherwise {@code false}
     * @throws org.example.habitrabbit.Exceptions.UnauthorizedException if the session cookie is missing/invalid
     * @throws org.example.habitrabbit.Exceptions.NotFoundException if the habit does not exist
     * @throws org.example.habitrabbit.Exceptions.ForbiddenException if the habit does not belong to the user
     */
    @GetMapping("/done/{habitId}")
    public ResponseEntity<Boolean> getDoneForToday(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable @Min(1) long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);

        log.info("GET /api/tracker/done/{} userId={}", habitId, userId);
        boolean isDoneToday = trackerService.isHabitDoneOnDate(habitId, userId, LocalDate.now());
        log.info("GET /api/tracker/done/{} userId={} -> {}", habitId, userId, isDoneToday);

        return ResponseEntity.ok(isDoneToday);
    }
}
