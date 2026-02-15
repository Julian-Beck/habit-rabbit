package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.HabitEntityDaily;
import org.example.habitrabbit.Exceptions.UnauthorizedException;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.HabitService;
import org.example.habitrabbit.Services.TrackerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HabitControllerTests {

    /**
     * Unit tests for HabitController.
     * - HabitService is mocked
     * - CookieService is mocked (no static getInstance)
     * - Controller throws exceptions (UnauthorizedException) for invalid cookie,
     *   which are mapped to HTTP status codes by RestExceptionHandler in MVC/Integration tests.
     */

    @Mock
    private TrackerService trackerService;

    @Mock
    private HabitService habitService;

    @Mock
    private CookieService cookieService;

    @InjectMocks
    private HabitController habitController;

    @Test
    public void testCreateHabit_return201() {

        HabitCreateDTO habitCreateDTO =
                new HabitCreateDTO(
                        "work on SE3 project",
                        1L,
                        FrequencyOfHabit.DAILY
                );

        HabitEntity habitEntity = new HabitEntityDaily();
        habitEntity.setName("work on SE3 project");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(habitService.create(1L, habitCreateDTO)).thenReturn(habitEntity);

        ResponseEntity<HabitEntity> response = habitController.create("cookie", habitCreateDTO);

        assertEquals(201, response.getStatusCodeValue(),"habit was created successfully");
        assertNotNull(response.getBody());
        assertEquals("work on SE3 project", response.getBody().getName());

        verify(habitService).create(1L, habitCreateDTO);
    }

    @Test
    public void testCreateHabit_shouldThrowUnauthorized() {

        HabitCreateDTO createDTO =
                new HabitCreateDTO(
                        "Test",
                        1L,
                        FrequencyOfHabit.DAILY
                );

        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> habitController.create("cookie", createDTO));

        verify(habitService, never()).create(anyLong(), any());
    }

    @Test
    public void testGetById_return200() {
        HabitEntity habitEntity = new HabitEntityDaily();
        habitEntity.setName("work on SE3 project");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(habitService.getByIdForOwner(10L, 1L)).thenReturn(habitEntity);

        ResponseEntity<HabitEntity> response = habitController.getById("cookie", 10L);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(habitEntity.getName(), response.getBody().getName());

        verify(habitService).getByIdForOwner(10L, 1L);
    }

    @Test
    public void testGetById_throwsUnauthorized() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> habitController.getById("cookie", 10L));

        verify(habitService, never()).getByIdForOwner(anyLong(), anyLong());
    }

    @Test
    public void testGetAll_return200() {
        HabitEntity habitEntity = new HabitEntityDaily();

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(habitService.getAllForUser(1L)).thenReturn(List.of(habitEntity));

        ResponseEntity<List<HabitEntity>> response = habitController.getAll("cookie");

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());

        verify(habitService).getAllForUser(1L);
    }

    @Test
    public void testGetAll_throwsUnauthorized() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> habitController.getAll("cookie"));

        verify(habitService, never()).getAllForUser(anyLong());
    }

    @Test
    public void testGetAllByCategory_return200() {
        HabitEntity habitEntity = new HabitEntityDaily();

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(habitService.getAllForUserByCategory(1L, 10L)).thenReturn(List.of(habitEntity));

        ResponseEntity<List<HabitEntity>> response = habitController.getAllByCategory("cookie", 10L);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());

        verify(habitService).getAllForUserByCategory(1L, 10L);
    }

    @Test
    public void testGetAllByCategory_throwsUnauthorized() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> habitController.getAllByCategory("cookie", 10L));

        verify(habitService, never()).getAllForUserByCategory(anyLong(), anyLong());
    }

    @Test
    public void testDelete_return204() {
        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        doNothing().when(trackerService).deleteAllForHabitAndUser(3L, 1L);

        ResponseEntity<Void> response = habitController.delete("cookie", 3L);

        assertEquals(204, response.getStatusCodeValue());
        verify(habitService).delete(3L, 1L);
    }

    @Test
    public void testDelete_throwsUnauthorized() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class,
                () -> habitController.delete("cookie", 3L));

        verify(habitService, never()).delete(anyLong(), anyLong());
    }
}
