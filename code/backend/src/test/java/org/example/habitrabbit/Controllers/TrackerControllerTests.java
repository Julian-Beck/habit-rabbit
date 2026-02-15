package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.HabitEntityDaily;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Exceptions.UnauthorizedException;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.TrackerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrackerControllerTests {
    /**
     * Unit tests for TrackerController.
     * - TrackerService is mocked
     * - CookieService is mocked (no static getInstance)
     * - Controller does NOT catch domain exceptions; RestExceptionHandler maps them in MVC/Integration tests.
     */

    @Mock
    private TrackerService trackerService;

    @Mock
    private CookieService cookieService;

    @InjectMocks
    private TrackerController trackerController;

    @Test
    void markHabitAsDoneForToday_shouldReturn201_whenValidCookie() {
        HabitEntity habit = new HabitEntityDaily();
        habit.setName("Read 10 pages");

        TrackerEntity tracker = new TrackerEntity();
        tracker.setHabit(habit);

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(trackerService.markHabitAsDone(eq(5L), eq(1L), any()))
                .thenReturn(tracker);

        ResponseEntity<String> response = trackerController.markHabitAsDoneForToday("cookie", 5L);

        assertEquals(201, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Read 10 pages"));

        verify(cookieService).requireUserId("cookie");
        verify(trackerService).markHabitAsDone(eq(5L), eq(1L), any());
    }

    @Test
    void markHabitAsDoneForToday_shouldThrowUnauthorized_whenCookieInvalid() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> trackerController.markHabitAsDoneForToday("cookie", 5L));

        verify(trackerService, never()).markHabitAsDone(anyLong(), anyLong(), any());
    }

    @Test
    void markHabitAsNotDoneForToday_shouldReturn200_whenValidCookie() {
        when(cookieService.requireUserId("cookie")).thenReturn(1L);

        ResponseEntity<String> response = trackerController.markHabitAsNotDoneForToday("cookie", 7L);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Habit 7"));

        verify(cookieService).requireUserId("cookie");
        verify(trackerService).markHabitAsNotDone(eq(7L), eq(1L), any());
    }

    @Test
    void markHabitAsNotDoneForToday_shouldThrowUnauthorized_whenCookieInvalid() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> trackerController.markHabitAsNotDoneForToday("cookie", 7L));

        verify(trackerService, never()).markHabitAsNotDone(anyLong(), anyLong(), any());
    }

    @Test
    void getTotalDoneCount_shouldReturn200_andTotal() {
        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(trackerService.countAllDoneEntriesForUser(1L)).thenReturn(42L);

        ResponseEntity<Long> response = trackerController.getTotalDoneCount("cookie");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(42L, response.getBody());

        verify(cookieService).requireUserId("cookie");
        verify(trackerService).countAllDoneEntriesForUser(1L);
    }

    @Test
    void getTotalDoneCount_shouldThrowUnauthorized_whenCookieInvalid() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> trackerController.getTotalDoneCount("cookie"));

        verify(trackerService, never()).countAllDoneEntriesForUser(anyLong());
    }

    @Test
    void getDoneForToday_shouldReturn200_true() {
        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(trackerService.isHabitDoneOnDate(eq(9L), eq(1L), any()))
                .thenReturn(true);

        ResponseEntity<Boolean> response = trackerController.getDoneForToday("cookie", 9L);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(true, response.getBody());

        verify(cookieService).requireUserId("cookie");
        verify(trackerService).isHabitDoneOnDate(eq(9L), eq(1L), any());
    }

    @Test
    void getDoneForToday_shouldReturn200_false() {
        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(trackerService.isHabitDoneOnDate(eq(9L), eq(1L), any()))
                .thenReturn(false);

        ResponseEntity<Boolean> response = trackerController.getDoneForToday("cookie", 9L);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(false, response.getBody());

        verify(cookieService).requireUserId("cookie");
        verify(trackerService).isHabitDoneOnDate(eq(9L), eq(1L), any());
    }

    @Test
    void getDoneForToday_shouldThrowUnauthorized_whenCookieInvalid() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> trackerController.getDoneForToday("cookie", 9L));

        verify(trackerService, never()).isHabitDoneOnDate(anyLong(), anyLong(), any());
    }
}
