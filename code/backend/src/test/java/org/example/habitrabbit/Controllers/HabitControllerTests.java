package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.HabitService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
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
     * - CookieService is mocked statically
     * - Only controller logic is tested
     */

    @Mock
    private HabitService habitService;

    private MockedStatic<CookieService> cookieMock;
    private CookieService cookieService;

    @InjectMocks
    private HabitController habitController;

    @BeforeEach
    public void setUp() {
        cookieMock = mockStatic(CookieService.class);
        cookieService = mock(CookieService.class);
        cookieMock.when(CookieService::getInstance).thenReturn(cookieService);
    }

    @AfterEach
    public void tearDown() {
        cookieMock.close();
    }

    @Test
    public void testCreateHabit_return201() {
        HabitCreateDTO habitCreateDTO = new HabitCreateDTO();
        habitCreateDTO.setName("work on SE3 project");

        HabitEntity habitEntity = new HabitEntity();
        habitEntity.setName("work on SE3 project");

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(habitService.create(1L, habitCreateDTO)).thenReturn(habitEntity);

        ResponseEntity<HabitEntity> response = habitController.create("cookie", habitCreateDTO);

        assertEquals(201, response.getStatusCodeValue(), "statuscode should be 201 created");
        assertNotNull(response.getBody(), "response body should not be null");
        assertEquals(habitCreateDTO.getName(), response.getBody().getName(), "name should match");

        //makes sure service is called with right params
        verify(habitService).create(1L, habitCreateDTO);
    }

    @Test
    public void testCreateHabit_return401() {
        HabitCreateDTO createDTO = new HabitCreateDTO();
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<HabitEntity> response = habitController.create("cookie", createDTO);
        assertEquals(401, response.getStatusCodeValue(), "statuscode should be 401 if invalid cookie");

        //in case invalid cookie service never called
        verify(habitService, never()).create(anyLong(), any());
    }

    @Test
    public void testGetById_return200() {
        HabitEntity habitEntity = new HabitEntity();
        habitEntity.setName("work on SE3 project");

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(habitService.getByIdForOwner(10L, 1L)).thenReturn(habitEntity);

        ResponseEntity<HabitEntity> response = habitController.getById("cookie", 10L);

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200ok");
        assertEquals(habitEntity.getName(), response.getBody().getName(), "habit names should match");
        verify(habitService).getByIdForOwner(10L, 1L);
    }

    @Test
    void testGetById_return401() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<HabitEntity> response = habitController.getById("cookie", 10L);

        assertEquals(401, response.getStatusCodeValue(), "Statuscode muss 401 sein bei ungültigem Cookie");
        verify(habitService, never()).getByIdForOwner(anyLong(), anyLong());

    }

    @Test
    public void testGetAll_return200() {
        HabitEntity habitEntity = new HabitEntity();
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(habitService.getAllForUser(1L)).thenReturn(List.of(habitEntity));

        ResponseEntity<List<HabitEntity>> response = habitController.getAll("cookie");

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200ok");
        assertFalse(response.getBody().isEmpty(), "list hsould not be empty");

        verify(habitService).getAllForUser(1L);
    }

    @Test
    void testGetAll_shouldReturn401_whenCookieInvalid() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);
        ResponseEntity<List<HabitEntity>> response = habitController.getAll("cookie");

        assertEquals(401, response.getStatusCodeValue(), "Statuscode should be 401 for invalid cookie");

        //makes sure in case invalid cookie service class is never called
        verify(habitService, never()).getAllForUser(anyLong());
    }

    @Test
    public void testGetAllByCategory_return200() {
        HabitEntity habitEntity = new HabitEntity();

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(habitService.getAllForUserByCategory(1L, 10L)).thenReturn(List.of(habitEntity));

        ResponseEntity<List<HabitEntity>> response = habitController.getAllByCategory("cookie", 10L);

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200ok");
        assertFalse(response.getBody().isEmpty(), "List shouldnt be empty");

        verify(habitService).getAllForUserByCategory(1L, 10L);
    }

    @Test
    void testGetAllByCategory_return401() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<List<HabitEntity>> response = habitController.getAllByCategory("cookie", 5L);

        assertEquals(401, response.getStatusCodeValue(), "Statuscode should be 401 for invalid cookie");
    }

    @Test
    public void testDelete_return204() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);

        ResponseEntity<Void> response = habitController.delete("cookie", 3L);

        assertEquals(204, response.getStatusCodeValue(), "Statuscode should be 204 no content");

        //makes sure controller calls service class fpr delete
        verify(habitService).delete(3L, 1L);
    }

    @Test
    void testDelete_return401() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(-1L);

        ResponseEntity<Void> response = habitController.delete("cookie", 3L);

        assertEquals(401, response.getStatusCodeValue(), "Statuscode muss 401 sein bei ungültigem Cookie");
        //verify(habitService, never()).delete(anyLong(), anyLong());
    }

}
