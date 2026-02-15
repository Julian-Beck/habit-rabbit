package org.example.habitrabbit.IntegrationTests;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.CookieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;


import java.util.Optional;

import static java.util.Arrays.stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc //mockmvc instance for fake http requests
@Transactional //reset db changes after each test

public class HabitIntegrationTests {

    //Integration Tests for habit related features:
    //tests ensure that weblayer, service, data (h2 database) work together correctly

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CookieService cookieService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserEntity testUser;
    private CategoryEntity testCategory;
    private String cookieForAuthentification;

    @BeforeEach
    public void setUp() {
        //create user for habits
        testUser = new UserEntity();
        testUser.setName("Emma");
        testUser.setPasswordHash("pwd");
        testUser = userRepository.save(testUser);

        //create category for habits
        testCategory = new CategoryEntity();
        testCategory.setName("Art");
        testCategory.setUser(testUser);
        testCategory = categoryRepository.save(testCategory);

        //prepare for authentification
        String rawToken = cookieService.createCookie(testUser.getId());
        cookieForAuthentification = "habitrabbit=" + rawToken;

    }

    @Test
    public void testCreateHabit() throws Exception {
        HabitCreateDTO createDTO = new HabitCreateDTO("painting", testCategory.getId(), FrequencyOfHabit.WEEKLY);

        mockMvc.perform((post("/api/habit/create"))
                        .header("Cookie", cookieForAuthentification)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated());

        //db check
        Optional<HabitEntity> savedHabit = habitRepository.findAllByUser_Id(testUser.getId())
                .stream()
                .filter(habit -> habit.getName().equals("painting"))
                .findFirst();

        assertTrue(savedHabit.isPresent(), "The habit should be stored in the database.");
        assertEquals("painting", savedHabit.get().getName(), "The stored habit name should be painting.");

    }

    @Test
    public void testDeleteHabit_shouldRemoveHabitFromDatabase() throws Exception {
        //habit which we want to delete
        HabitEntity testDeleteHabit = new HabitEntity();
        testDeleteHabit.setName("Older Habit to delete");
        testDeleteHabit.setUser(testUser);
        testDeleteHabit.setCategory(testCategory);
        testDeleteHabit = habitRepository.save(testDeleteHabit);

        // Request deleting by ID
        mockMvc.perform(delete("/api/habit/" + testDeleteHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isNoContent()); // Assert HTTP 204 No Content

        // make sure it no longer exists
        assertTrue(habitRepository.findById(testDeleteHabit.getId()).isEmpty(), "Habit shoul be removed from DB and not exist.");

    }

    @Test
    public void testGetAllHabits() throws Exception {
        HabitEntity testHabit1 = new HabitEntity();
        testHabit1.setName("painting");
        testHabit1.setUser(testUser);
        testHabit1.setCategory(testCategory);
        testHabit1.setFrequency(FrequencyOfHabit.WEEKLY);
        habitRepository.save(testHabit1);

        HabitEntity testHabit2 = new HabitEntity();
        testHabit2.setName("play piano");
        testHabit2.setUser(testUser);
        testHabit2.setCategory(testCategory);
        testHabit2.setFrequency(FrequencyOfHabit.DAILY);
        habitRepository.save(testHabit2);


        mockMvc.perform(get("/api/habit/all")
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("painting"))
                .andExpect(jsonPath("$[1].name").value("play piano"));
    }

    @Test
    public void testGetHabitByCategory() throws Exception {
        HabitEntity habitEntity = new HabitEntity();
        habitEntity.setName("painting");
        habitEntity.setUser(testUser);
        habitEntity.setCategory(testCategory);
        habitEntity.setFrequency(FrequencyOfHabit.WEEKLY);
        habitRepository.save(habitEntity);

        mockMvc.perform(get("/api/habit/all/by-category/" + testCategory.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("painting"));
    }
}



