package org.example.habitrabbit.Demo;

import org.example.habitrabbit.Configurations.DemoProperties;
import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.CategoryService;
import org.example.habitrabbit.Services.HabitService;
import org.example.habitrabbit.Services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Seeds the database with demo data on application startup.
 *
 * <p>
 * Execution is controlled via {@link DemoProperties} (e.g. {@code demo.enabled}).
 * When enabled, a demo user is created and initialized with example categories and habits.
 * </p>
 */
@Component
public class DemoDataExecutor implements CommandLineRunner {

    private final UserService userService;
    private final DemoProperties demoProperties;
    private final CategoryService categoryService;
    private final HabitService habitService;

    private static final Logger log = LoggerFactory.getLogger(DemoDataExecutor.class);
    private final UserRepository userRepository;

    /**
     * Creates a new {@link DemoDataExecutor}.
     *
     * @param userService     service used to create the demo user and initialize user state
     * @param demoProperties  configuration properties that toggle demo data generation
     * @param categoryService service used to create demo categories
     * @param habitService    service used to create demo habits
     */
    public DemoDataExecutor(UserService userService, DemoProperties demoProperties,
                            CategoryService categoryService, HabitService habitService, UserRepository userRepository) {
        this.userService = userService;
        this.demoProperties = demoProperties;
        this.categoryService = categoryService;
        this.habitService = habitService;
        this.userRepository = userRepository;
    }

    /**
     * Generates demo data if enabled via configuration.
     *
     * <p>
     * Creates a demo user, initializes login streak metadata and adds a small set of example
     * categories and habits.
     * </p>
     *
     * @param args command line arguments (not used)
     */
    @Override
    public void run(String... args) {

        if (!demoProperties.isEnabled()) {
            log.info("Demo data generation is disabled.");
            return;
        }

        log.info("Generating demo data...");

        String username = "demo";
        String password = "demo";
        String description = "Demo user with habits, categories and streak";

        UserEntity user = userService.createUserIfUnique(
                new UserRegisterDTO(username, password, description)
        );


        user.setLoginStreak(7);
        user.setLastLoginDate(LocalDate.now());
        userRepository.save(user);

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

        log.info("Demo categories and habits created.");
    }
}
