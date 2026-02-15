package org.example.habitrabbit.Services;

import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.ConflictException;
import org.example.habitrabbit.Exceptions.ForbiddenException;
import org.example.habitrabbit.Exceptions.NotFoundException;
import org.example.habitrabbit.Exceptions.PersistenceException;
import org.example.habitrabbit.Exceptions.ValidationException;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrackerServiceTests {

    @Mock
    private TrackerRepository trackerRepository;

    @Mock
    private HabitRepository habitRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TrackerService trackerService;

    private UserEntity user;
    private HabitEntity habit;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setId(1L);
        user.setName("Emma");
        user.setHabits(new HashSet<>()); // important: getTrackerCount iterates habits

        habit = new HabitEntity();
        habit.setId(10L);
        habit.setName("work on SE3");
        habit.setUser(user);
        habit.setFrequency(FrequencyOfHabit.DAILY);

        user.getHabits().add(habit);
    }

    @Test
    void isHabitDone_shouldThrowValidation_whenHabitNull() {
        ValidationException ex = assertThrows(
                ValidationException.class,
                () -> trackerService.isHabitDone(null)
        );
        assertEquals("Habit must not be null", ex.getMessage());
    }

    @Test
    void isHabitDone_shouldReturnFalse_whenFrequencyUnsupportedOrNull() {
        habit.setFrequency(null);
        assertFalse(trackerService.isHabitDone(habit));
    }

    @Test
    void markHabitAsDone_shouldThrowValidation_whenUserIdInvalid() {
        ValidationException ex = assertThrows(
                ValidationException.class,
                () -> trackerService.markHabitAsDone(1L, 0L, LocalDate.now())
        );
        assertEquals("UserId must be valid", ex.getMessage());
    }

    @Test
    void markHabitAsDone_shouldThrowValidation_whenHabitIdInvalid() {
        ValidationException ex = assertThrows(
                ValidationException.class,
                () -> trackerService.markHabitAsDone(0L, 1L, LocalDate.now())
        );
        assertEquals("HabitId must be valid", ex.getMessage());
    }

    @Test
    void markHabitAsDone_shouldThrowValidation_whenDateNull() {
        ValidationException ex = assertThrows(
                ValidationException.class,
                () -> trackerService.markHabitAsDone(1L, 1L, null)
        );
        assertEquals("Date must not be null", ex.getMessage());
    }

    @Test
    void markHabitAsDone_shouldThrowNotFound_whenHabitMissing() {
        when(habitRepository.findById(10L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> trackerService.markHabitAsDone(10L, 1L, LocalDate.now())
        );
        assertEquals("Habit 10 not found", ex.getMessage());
    }

    @Test
    void markHabitAsDone_shouldThrowForbidden_whenNotOwner() {
        UserEntity other = new UserEntity();
        other.setId(999L);

        HabitEntity foreignHabit = new HabitEntity();
        foreignHabit.setId(10L);
        foreignHabit.setUser(other);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(foreignHabit));

        ForbiddenException ex = assertThrows(
                ForbiddenException.class,
                () -> trackerService.markHabitAsDone(10L, 1L, LocalDate.now())
        );
        assertEquals("Not owner of habit 10", ex.getMessage());
    }

    @Test
    void markHabitAsDone_shouldThrowConflict_whenAlreadyDoneForDate() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(trackerRepository.existsByHabitAndCompletingDate(habit, date)).thenReturn(true);

        ConflictException ex = assertThrows(
                ConflictException.class,
                () -> trackerService.markHabitAsDone(10L, 1L, date)
        );
        assertEquals("Habit 10 already marked as done for 2026-02-15", ex.getMessage());

        verify(trackerRepository, never()).save(any());
    }

    @Test
    void markHabitAsDone_shouldReturnTracker_whenSuccess() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(trackerRepository.existsByHabitAndCompletingDate(habit, date)).thenReturn(false);

        TrackerEntity saved = new TrackerEntity();
        saved.setId(123L);
        saved.setHabit(habit);
        saved.setCompletingDate(date);
        saved.setUser(user);

        when(trackerRepository.save(any(TrackerEntity.class))).thenReturn(saved);

        TrackerEntity result = trackerService.markHabitAsDone(10L, 1L, date);

        assertNotNull(result);
        assertEquals(123L, result.getId());
        assertEquals(habit, result.getHabit());
        assertEquals(date, result.getCompletingDate());
        assertEquals(user, result.getUser());

        verify(trackerRepository).save(any(TrackerEntity.class));
    }

    @Test
    void markHabitAsDone_shouldThrowPersistence_whenRepoSaveFails() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(trackerRepository.existsByHabitAndCompletingDate(habit, date)).thenReturn(false);
        when(trackerRepository.save(any(TrackerEntity.class))).thenThrow(new RuntimeException("db down"));

        PersistenceException ex = assertThrows(
                PersistenceException.class,
                () -> trackerService.markHabitAsDone(10L, 1L, date)
        );

        assertTrue(ex.getMessage().contains("Failed to mark habit 10 as done"));
        assertNotNull(ex.getCause());
    }

    @Test
    void markHabitAsNotDone_shouldThrowNotFound_whenNoDoneEntryForDate() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(trackerRepository.findByHabitAndCompletingDate(habit, date)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> trackerService.markHabitAsNotDone(10L, 1L, date)
        );
        assertEquals("No done-entry for habit 10 on 2026-02-15", ex.getMessage());
    }

    @Test
    void markHabitAsNotDone_shouldDeleteTracker_whenSuccess() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        TrackerEntity existing = new TrackerEntity();
        existing.setId(77L);
        existing.setHabit(habit);
        existing.setCompletingDate(date);
        existing.setUser(user);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(trackerRepository.findByHabitAndCompletingDate(habit, date)).thenReturn(Optional.of(existing));

        trackerService.markHabitAsNotDone(10L, 1L, date);

        verify(trackerRepository).delete(existing);
    }

    @Test
    void markHabitAsNotDone_shouldThrowPersistence_whenDeleteFails() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        TrackerEntity existing = new TrackerEntity();
        existing.setId(77L);
        existing.setHabit(habit);
        existing.setCompletingDate(date);
        existing.setUser(user);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(trackerRepository.findByHabitAndCompletingDate(habit, date)).thenReturn(Optional.of(existing));
        doThrow(new RuntimeException("db down")).when(trackerRepository).delete(existing);

        PersistenceException ex = assertThrows(
                PersistenceException.class,
                () -> trackerService.markHabitAsNotDone(10L, 1L, date)
        );

        assertTrue(ex.getMessage().contains("Failed to undo done-entry for habit 10 on 2026-02-15"));
        assertNotNull(ex.getCause());
    }

    @Test
    void isHabitDoneOnDate_shouldThrowForbidden_whenNotOwner() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        UserEntity other = new UserEntity();
        other.setId(999L);

        HabitEntity foreignHabit = new HabitEntity();
        foreignHabit.setId(10L);
        foreignHabit.setUser(other);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(foreignHabit));

        ForbiddenException ex = assertThrows(
                ForbiddenException.class,
                () -> trackerService.isHabitDoneOnDate(10L, 1L, date)
        );
        assertEquals("Not owner of habit 10", ex.getMessage());
    }

    @Test
    void isHabitDoneOnDate_shouldReturnTrueOrFalse_fromRepo() {
        LocalDate date = LocalDate.of(2026, 2, 15);

        when(habitRepository.findById(10L)).thenReturn(Optional.of(habit));
        when(trackerRepository.existsByHabitAndCompletingDate(habit, date)).thenReturn(true);

        assertTrue(trackerService.isHabitDoneOnDate(10L, 1L, date));

        when(trackerRepository.existsByHabitAndCompletingDate(habit, date)).thenReturn(false);
        assertFalse(trackerService.isHabitDoneOnDate(10L, 1L, date));
    }

    @Test
    void countAllDoneEntriesForUser_shouldThrowValidation_whenUserIdInvalid() {
        ValidationException ex = assertThrows(
                ValidationException.class,
                () -> trackerService.countAllDoneEntriesForUser(0L)
        );
        assertEquals("UserId must be valid", ex.getMessage());
    }

    @Test
    void countAllDoneEntriesForUser_shouldThrowNotFound_whenUserMissing() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> trackerService.countAllDoneEntriesForUser(1L)
        );
        assertEquals("User 1 not found", ex.getMessage());
    }

    @Test
    void countAllDoneEntriesForUser_shouldReturnTrackerCount_fromUser() {
        // Arrange
        user.setHabits(new HashSet<>());          // WICHTIG
        habit.setTrackers(new ArrayList<>());     // WICHTIG

        habit.getTrackers().add(new TrackerEntity());
        habit.getTrackers().add(new TrackerEntity());

        user.getHabits().add(habit);             // WICHTIG: sonst bleibt count 0
        habit.setUser(user);                     // optional, aber sauber

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        long total = trackerService.countAllDoneEntriesForUser(1L);

        // Assert
        assertEquals(2L, total);
    }

}
