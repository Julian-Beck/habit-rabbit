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

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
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
    private CookieService cookieService;

    @Autowired
    private MockMvc mockMvc;

    private UserEntity testUser;
    private CategoryEntity testCategory;
    private HabitEntity dailyHabit;
    private HabitEntity weeklyHabit;
    private String cookieForAuthentification;


    @Autowired
    private CategoryRepository categoryRepository;


    @BeforeEach
    public void setUp() {
        trackerRepository.deleteAll();
        habitRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new UserEntity();
        testUser.setName("Harshenee");
        testUser = userRepository.save(testUser);

        testCategory = new CategoryEntity();
        testCategory.setName("health");
        testCategory.setUser(testUser);
        testCategory= categoryRepository.save(testCategory);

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
        cookieForAuthentification = "habitrabbit=" + rawToken;

    }

    @Test
    public void testMarkDAILYHabitAsDone_shouldCreateTracker() throws Exception {
        //call endpoint to mark habit as done
        mockMvc.perform(post("/api/tracker/done/" + dailyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated()) //201
                .andExpect(content().string(containsString("marked as done")));

        //check if tracking entry exists in db
        assertTrue(trackerRepository.findByHabitAndCompletingDate(dailyHabit, LocalDate.now()).isPresent(),
                "Tracker entry should be in DB");
        assertEquals(1, trackerRepository.count(), "there should be only 1 entry");
    }

    @Test
    public void testMarkDAILYHabitAsNOTDone_shouldRemoveTrackerEntry() throws Exception {
        // mark as done
        mockMvc.perform(post("/api/tracker/done/" + dailyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated());

        // undo
        mockMvc.perform(post("/api/tracker/undo/" + dailyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk());

        assertEquals(0, trackerRepository.count());
    }
    @Test
    public void testMarkHabitAsDone_return404() throws Exception {
        //case habit doesnt exists

        mockMvc.perform(post("/api/tracker/done/999999")
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isNotFound());

        assertEquals(0, trackerRepository.count());
    }

    @Test
    public void testCheckDoneStatus_returnTrueIFDone() throws Exception {
        mockMvc.perform(post("/api/tracker/done/" + dailyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tracker/done/" + dailyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    public void testMarkWEEKLYhabitAsDone() throws Exception {
        // mark weekly habit done today (assume today is within this week)
        mockMvc.perform(post("/api/tracker/done/" + weeklyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tracker/done/" + weeklyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // simulate old entry from last week
        trackerRepository.deleteAll();
        LocalDate lastWeek = LocalDate.now().minusWeeks(1);
        TrackerEntity oldTracker = new TrackerEntity();
        oldTracker.setHabit(weeklyHabit);
        oldTracker.setUser(testUser);
        oldTracker.setCompletingDate(lastWeek);
        trackerRepository.save(oldTracker);

        mockMvc.perform(get("/api/tracker/done/" + weeklyHabit.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentification))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    public void testGetDoneForToday_shouldReturnTrue_whenHabitDone() throws Exception {
        mockMvc.perform(post("/api/tracker/done/" + dailyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tracker/done/" + dailyHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }


}
