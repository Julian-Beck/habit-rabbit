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
    public ResponseEntity<String> markHabitAsDoneForToday(@PathVariable long habitId) {
        LocalDate today = LocalDate.now();

        Optional<TrackerEntity> tracker = trackerService.markHabitAsDone(habitId, today);

        if (tracker.isPresent()) {
            return new ResponseEntity<>("Habit " + tracker.get().getHabit().getName()+ " marked as done for today", HttpStatus.CREATED);
        } else {
            if (trackerService.isHabitDoneOnDate(habitId, today)) {
                return new ResponseEntity<>("Habit with ID " + habitId + "is already marked as done.", HttpStatus.CONFLICT);
            }
            return new ResponseEntity<>("Habit with ID " + habitId + " not found",HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Reverts the completion status of a habit for the current date.
     *
     * @param habitId the unique identifier of the habit to be unmarked
     * @return 200 OK if the entry was successfully deleted,
     * or 404 Not Found if no completion entry existed
     */
    @PostMapping("/undo/{habitId}")
    public ResponseEntity<String> markHabitAsNotDoneForToday(@PathVariable long habitId) {
        LocalDate today = LocalDate.now();

        boolean deleted = trackerService.markHabitAsNotDone(habitId, today);

        if (deleted) {
            return new ResponseEntity<>("Habit with ID "+ habitId + " is now not marked anymore", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Habit with ID " + habitId + " does not exist", HttpStatus.NOT_FOUND);
        }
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
            @RequestHeader(value = HttpHeaders.COOKIE, required = false) String cookieHeader
    ) {
        if (cookieHeader == null) return ResponseEntity.badRequest().build();

        Long userId = CookieService.getInstance().getUserIdIfActive(cookieHeader);
        if (userId == -1L) return ResponseEntity.status(401).build();

        long total = trackerService.countAllDoneEntriesForUser(userId);
        return ResponseEntity.ok(total);
    }

    /**
     * Checks if a specific habit is already marked as completed for today.
     *
     * @param habitId the ID of the habit to check
     * @return true if completed today, false otherwise
     */
    @GetMapping("/done/{habitId}")
    public ResponseEntity<Boolean> getDoneForToday(@PathVariable long habitId) {
        LocalDate today = LocalDate.now();
        boolean isDoneToday = trackerService.isHabitDoneOnDate(habitId, today);
        return ResponseEntity.ok(isDoneToday);
    }
}
