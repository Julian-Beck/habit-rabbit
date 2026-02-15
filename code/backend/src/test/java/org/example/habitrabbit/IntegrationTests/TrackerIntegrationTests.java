package org.example.habitrabbit.IntegrationTests;

import org.example.habitrabbit.Entities.*;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.CookieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TrackerIntegrationTests {

    @Autowired
    private TrackerRepository trackerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CookieService cookieService;

    @Autowired
    private MockMvc mockMvc;

    private UserEntity testUser;
    private CategoryEntity testCategory;
    private HabitEntity dailyHabit;
    private HabitEntity weeklyHabit;
    private String cookieForAuthentication;

    @BeforeEach
    public void setUp() {
        trackerRepository.deleteAll();
        habitRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new UserEntity();
        testUser.setName("Harshenee");
        testUser.setPasswordHash("pwd");
        testUser = userRepository.save(testUser);

        testCategory = new CategoryEntity();
        testCategory.setName("health");
        testCategory.setUser(testUser);
        testCategory = categoryRepository.save(testCategory);

        dailyHabit = new HabitEntity();
        dailyHabit.setName("take medicine");
        dailyHabit.setFrequency(FrequencyOfHabit.DAILY);
        dailyHabit.setUser(testUser);
        dailyHabit.setCategory(testCategory);
        dailyHabit = habitRepository.save(dailyHabit);

        weeklyHabit = new HabitEntity();
        weeklyHabit.setName("jogging");
        weeklyHabit.setFrequency(FrequencyOfHabit.WEEKLY);
        weeklyHabit.setUser(testUser);
        weeklyHabit.setCategory(testCategory);
        weeklyHabit = habitRepository.save(weeklyHabit);

        String rawToken = cookieService.createCookie(testUser.getId());
        cookieForAuthentication = "habitrabbit=" + rawToken;
    }

    @Test
    public void testMarkDailyHabitAsDone_shouldCreateTracker() throws Exception {
        mockMvc.perform(post("/api/tracker/done/" + dailyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("marked as done")));

        assertTrue(trackerRepository.findByHabitAndCompletingDate(dailyHabit, LocalDate.now()).isPresent(),
                "Tracker entry should be in DB");
        assertEquals(1, trackerRepository.count(), "there should be only 1 entry");
    }

    @Test
    public void testUndoDailyHabit_shouldRemoveTrackerEntry() throws Exception {
        mockMvc.perform(post("/api/tracker/done/" + dailyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/tracker/undo/" + dailyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("not marked")));

        assertEquals(0, trackerRepository.count());
    }

    @Test
    public void testMarkHabitAsDone_shouldReturn404_whenHabitMissing() throws Exception {
        mockMvc.perform(post("/api/tracker/done/999999")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isNotFound());

        assertEquals(0, trackerRepository.count());
    }

    @Test
    public void testGetDoneForToday_shouldReturnTrue_whenDone() throws Exception {
        mockMvc.perform(post("/api/tracker/done/" + dailyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tracker/done/" + dailyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    public void testWeeklyHabit_doneThisWeek_thenOldLastWeekShouldBeFalse() throws Exception {
        mockMvc.perform(post("/api/tracker/done/" + weeklyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tracker/done/" + weeklyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        trackerRepository.deleteAll();

        LocalDate lastWeek = LocalDate.now().minusWeeks(1);
        TrackerEntity oldTracker = new TrackerEntity();
        oldTracker.setHabit(weeklyHabit);
        oldTracker.setUser(testUser);
        oldTracker.setCompletingDate(lastWeek);
        trackerRepository.save(oldTracker);

        mockMvc.perform(get("/api/tracker/done/" + weeklyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }
}

