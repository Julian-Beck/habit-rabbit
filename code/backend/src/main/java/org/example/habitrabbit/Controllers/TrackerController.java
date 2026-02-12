package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.TrackerService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

/**
 * REST controller for managing habit tracking progress.
 * This controller handles the daily completion of habits, which serves as
 * the primary data source for the leveling and reward system.
 */
@RestController
@RequestMapping("/api/tracker")
public class TrackerController {
    private final TrackerService trackerService;

    /**
     * Initializes the controller with the required tracking service.
     *
     * @param trackerService the service containing business logic for habit progress
     */
    public TrackerController(TrackerService trackerService) {
        this.trackerService = trackerService;
    }

    /**
     * Marks a specific habit as completed for the current date.
     * @param habitId the unique identifier of the habit to be marked
     * @return a ResponseEntity with a success message (201),
     * a conflict message if already completed today (409),
     * or a not found message (404)
     */
    @PostMapping("/done/{habitId}")
    public ResponseEntity<String> markHabitAsDoneForToday(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);
        TrackerEntity tracker = trackerService.markHabitAsDone(habitId, userId, LocalDate.now());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Habit " + tracker.getHabit().getName() + " marked as done for today");
    }


    /**
     * Reverts the completion status of a habit for the current date.
     *
     * @param habitId the unique identifier of the habit to be unmarked
     * @return 200 OK if the entry was successfully deleted,
     * or 404 Not Found if no completion entry existed
     */
    @PostMapping("/undo/{habitId}")
    public ResponseEntity<String> markHabitAsNotDoneForToday(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);
        trackerService.markHabitAsNotDone(habitId, userId, LocalDate.now()); // void, wirft Exceptions
        return ResponseEntity.ok("Habit with ID " + habitId + " is now not marked anymore");
    }


    /**
     * Retrieves the total number of completed habits for the authenticated user.
     * This count is a key metric for the progression and reward engine.
     *
     * @param cookieHeader the session cookie required for user identification
     * @return the total count of all "done" entries for the user,
     * or 401 Unauthorized
     */
    @GetMapping("/done/count")
    public ResponseEntity<Long> getTotalDoneCount(
            @RequestHeader(HttpHeaders.COOKIE) String cookieHeader
    ) {
        long userId = CookieService.getInstance().requireUserId(cookieHeader);
        long total = trackerService.countAllDoneEntriesForUser(userId); // wirft NotFound falls user weg
        return ResponseEntity.ok(total);
    }


    /**
     * Checks if a specific habit is already marked as completed for today.
     *
     * @param habitId the ID of the habit to check
     * @return true if completed today, false otherwise
     */
    @GetMapping("/done/{habitId}")
    public ResponseEntity<Boolean> getDoneForToday(
            @RequestHeader(HttpHeaders.COOKIE) String cookie,
            @PathVariable long habitId
    ) {
        long userId = CookieService.getInstance().requireUserId(cookie);
        boolean isDoneToday = trackerService.isHabitDoneOnDate(habitId, userId, LocalDate.now());
        return ResponseEntity.ok(isDoneToday);
    }

}
