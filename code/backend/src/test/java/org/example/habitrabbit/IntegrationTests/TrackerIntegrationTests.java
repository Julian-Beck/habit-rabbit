package org.example.habitrabbit.IntegrationTests;

import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    private MockMvc mockMvc;

    private UserEntity testUser;
    private HabitEntity testHabit;
    private CategoryEntity testCategory;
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

        testHabit = new HabitEntity();
        testHabit.setName("take medicine");
        testHabit.setFrequency(FrequencyOfHabit.DAILY);
        testHabit.setUser(testUser);
        testHabit.setCategory(testCategory);
        testHabit = habitRepository.save(testHabit);

        String rawToken = CookieService.getInstance().createCookie(testUser.getId());
        cookieForAuthentification = "habitrabbit=" + rawToken;

    }

    @Test
    public void testmarkHabitAsDone_shouldCreateTrackerEntity() throws Exception {
        //call endpoint to mark habit as done
        mockMvc.perform(post("/api/tracker/done/" + testHabit.getId())
                .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated()) //201
                .andExpect(content().string(containsString("marked as done")));

        //check if tracking entry exists in db
        assertTrue(trackerRepository.findByHabitAndCompletingDate(testHabit, LocalDate.now()).isPresent(),
                "Tracker entry should be in DB");
        assertEquals(1, trackerRepository.count(), "there should be only 1 entry");
    }

    @Test
    public void testmarkHabitAsNOTDone_shouldRemoveTrackerEntry() throws Exception {
        // mark as done
        mockMvc.perform(post("/api/tracker/done/" + testHabit.getId())
                .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated());

        // undo
        mockMvc.perform(post("/api/tracker/undo/" + testHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk());

        assertEquals(0, trackerRepository.count());
    }

    @Test
    public void getDoneForToday_shouldReturnTrue_whenHabitDone() throws Exception {
        mockMvc.perform(post("/api/tracker/done/" + testHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tracker/done/" + testHabit.getId())
                        .header("Cookie", cookieForAuthentification))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

}
