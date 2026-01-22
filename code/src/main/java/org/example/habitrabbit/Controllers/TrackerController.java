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

@RestController
@RequestMapping("/api/tracker")
public class TrackerController {
    private final TrackerService trackerService;

    public TrackerController(TrackerService trackerService) {
        this.trackerService = trackerService;
    }
    //POST /api/tracker/done/{habitId}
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

    @GetMapping("/done/count")
    public ResponseEntity<Long> getTotalDoneCount(
            @RequestHeader(value = HttpHeaders.COOKIE, required = false) String cookieHeader
    ) {
        if (cookieHeader == null) return ResponseEntity.badRequest().build();

        String v = CookieService.getInstance().getCookieValue(cookieHeader, "habitrabbit");
        Long userId = CookieService.getInstance().getUserIdIfActive(v);
        if (userId == null) return ResponseEntity.badRequest().build();

        long total = trackerService.countAllDoneEntriesForUser(userId);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/done/{habitId}")
    public ResponseEntity<Boolean> getDoneForToday(@PathVariable long habitId) {
        LocalDate today = LocalDate.now();
        boolean isDoneToday = trackerService.isHabitDoneOnDate(habitId, today);
        return ResponseEntity.ok(isDoneToday);
    }
}
