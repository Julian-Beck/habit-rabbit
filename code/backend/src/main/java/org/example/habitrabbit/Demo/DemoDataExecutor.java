package org.example.habitrabbit.Demo;

import org.example.habitrabbit.Configurations.DemoProperties;
import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.HabitService;
import org.example.habitrabbit.Services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Executor class that populates the database with initial demo data upon application startup.
 * It uses the {@link CommandLineRunner} interface to trigger the data generation if enabled
 * in the application properties.
 */
@Component
public class DemoDataExecutor implements CommandLineRunner {

    private final UserService userService;
    private final DemoProperties demoProperties;
    private final CategoryService categoryService;
    private final HabitService habitService;

    private static final Logger log = LoggerFactory.getLogger(DemoDataExecutor.class);

    /**
     * Constructs the DemoDataExecutor with necessary services for data creation.
     *
     * @param userService     service to handle user creation and streaks
     * @param demoProperties  configuration properties to toggle demo data generation
     * @param categoryService service to handle category creation
     * @param habitService    service to handle habit creation
     */
    public DemoDataExecutor(UserService userService, DemoProperties demoProperties,
                            CategoryService categoryService, HabitService habitService) {
        this.userService = userService;
        this.demoProperties = demoProperties;
        this.categoryService = categoryService;
        this.habitService = habitService;
    }

    /**
     * Entry point for the demo data generation.
     * Checks if the feature is enabled and proceeds to create a demo user,
     * sets up a login streak, and initializes several categories and habits.
     *
     * @param args command line arguments (not used)
     */
    @Override
    public void run(String... args) {

        if (!demoProperties.isEnabled()) {
            log.info("Demo data NOT ACTIVATED.... ");
            return;
        }
        log.info("Demo data is being created.... time for a thank you. - You're Welcome! :)");

        String username = "demo";
        String password = "demo";
        String description = "Demo user with habits, categories and streak";

        UserEntity user = userService.createUserIfUnique(
                new UserRegisterDTO(username, password, description)
        );

        user.setLoginStreak(7);
        user.setLastLoginDate(LocalDate.now());
        userService.updateStreakWhenAppOpen(user.getId());

        log.info("Demo streak initialized: {} days", user.getLoginStreak());

        CategoryEntity health = categoryService.create("Health", user.getId());
        CategoryEntity work = categoryService.create("Work", user.getId());
        CategoryEntity hobby = categoryService.create("Hobby", user.getId());

        habitService.create(user.getId(), new HabitCreateDTO("Drink Water", health.getId(), FrequencyOfHabit.DAILY));
        habitService.create(user.getId(), new HabitCreateDTO("Exercise", health.getId(), FrequencyOfHabit.WEEKLY));

        habitService.create(user.getId(), new HabitCreateDTO("Emails", work.getId(), FrequencyOfHabit.DAILY));
        habitService.create(user.getId(), new HabitCreateDTO("Meetings", work.getId(), FrequencyOfHabit.WEEKLY));

        habitService.create(user.getId(), new HabitCreateDTO("Read", hobby.getId(), FrequencyOfHabit.DAILY));
        habitService.create(user.getId(), new HabitCreateDTO("Guitar Practice", hobby.getId(), FrequencyOfHabit.WEEKLY));

        log.info("Categories and habits are created.");

    }
}
