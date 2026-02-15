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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class HabitIntegrationTests {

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
    private String cookieForAuthentication;

    @BeforeEach
    public void setUp() {
        testUser = new UserEntity();
        testUser.setName("Emma");
        testUser.setPasswordHash("pwd");
        testUser = userRepository.save(testUser);

        testCategory = new CategoryEntity();
        testCategory.setName("Art");
        testCategory.setUser(testUser);
        testCategory = categoryRepository.save(testCategory);

        String rawToken = cookieService.createCookie(testUser.getId());
        cookieForAuthentication = "habitrabbit=" + rawToken;
    }

    @Test
    public void testCreateHabit_shouldStoreInDb() throws Exception {
        HabitCreateDTO createDTO = new HabitCreateDTO("painting", testCategory.getId(), FrequencyOfHabit.WEEKLY);

        mockMvc.perform(post("/api/habit/create")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("painting"))
                .andExpect(jsonPath("$.frequency").value("WEEKLY"));

        Optional<HabitEntity> savedHabit = habitRepository.findAllByUser_Id(testUser.getId()).stream()
                .filter(h -> "painting".equals(h.getName()))
                .findFirst();

        assertTrue(savedHabit.isPresent(), "The habit should be stored in the database.");
        assertEquals("painting", savedHabit.get().getName(), "The stored habit name should be painting.");
    }

    @Test
    public void testCreateHabit_withoutCookie_shouldReturnUnauthorized() throws Exception {
        HabitCreateDTO createDTO = new HabitCreateDTO("painting", testCategory.getId(), FrequencyOfHabit.WEEKLY);

        mockMvc.perform(post("/api/habit/create")
                        //request without cookie
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isUnauthorized());
    }


    @Test
    public void testCreateHabit_withCategoryFromAnotherUser_shouldReturnForbidden() throws Exception {
        // another User
        UserEntity otherUser = new UserEntity();
        otherUser.setName("Jana");
        otherUser.setPasswordHash("Jana123");
        otherUser = userRepository.save(otherUser);

        CategoryEntity otherCategory = new CategoryEntity();
        otherCategory.setName("ForeignCategory");
        otherCategory.setUser(otherUser);
        otherCategory = categoryRepository.save(otherCategory);

        HabitCreateDTO createDTO = new HabitCreateDTO("painting", otherCategory.getId(), FrequencyOfHabit.WEEKLY);

        mockMvc.perform(post("/api/habit/create")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isForbidden());
    }


    @Test
    public void testDeleteHabit_shouldRemoveHabitFromDatabase() throws Exception {
        HabitEntity testDeleteHabit = new HabitEntity();
        testDeleteHabit.setName("Older Habit to delete");
        testDeleteHabit.setUser(testUser);
        testDeleteHabit.setCategory(testCategory);
        testDeleteHabit.setFrequency(FrequencyOfHabit.DAILY);
        testDeleteHabit = habitRepository.save(testDeleteHabit);

        mockMvc.perform(delete("/api/habit/" + testDeleteHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isNoContent());

        assertTrue(habitRepository.findById(testDeleteHabit.getId()).isEmpty(),
                "Habit should be removed from DB and not exist.");
    }

    @Test
    public void testDeleteHabit_returnNotFound() throws Exception {
        mockMvc.perform(delete("/api/habit/999999")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isNotFound());

    }

    @Test
    public void testGetAllHabits_shouldReturnAllForUser() throws Exception {
        HabitEntity h1 = new HabitEntity();
        h1.setName("painting");
        h1.setUser(testUser);
        h1.setCategory(testCategory);
        h1.setFrequency(FrequencyOfHabit.WEEKLY);
        habitRepository.save(h1);

        HabitEntity h2 = new HabitEntity();
        h2.setName("play piano");
        h2.setUser(testUser);
        h2.setCategory(testCategory);
        h2.setFrequency(FrequencyOfHabit.DAILY);
        habitRepository.save(h2);

        mockMvc.perform(get("/api/habit/all")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", hasItem("painting")))
                .andExpect(jsonPath("$[*].name", hasItem("play piano")));
    }

    @Test
    public void testGetHabitByCategory_shouldReturnOnlyThatCategory() throws Exception {
        HabitEntity habitEntity = new HabitEntity();
        habitEntity.setName("painting");
        habitEntity.setUser(testUser);
        habitEntity.setCategory(testCategory);
        habitEntity.setFrequency(FrequencyOfHabit.WEEKLY);
        habitRepository.save(habitEntity);

        mockMvc.perform(get("/api/habit/all/by-category/" + testCategory.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[*].name", hasItem("painting")));
    }

    @Test
    public void testGetHabitByCategory_nonExistingCategory_shouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/habit/all/by-category/9999")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isNotFound());
    }

}

