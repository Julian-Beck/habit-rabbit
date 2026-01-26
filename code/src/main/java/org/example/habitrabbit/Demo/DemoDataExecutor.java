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
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DemoDataExecutor implements CommandLineRunner {

    private final UserService userService;
    private final DemoProperties demoProperties;
    private final CategoryService categoryService;
    private final HabitService habitService;

    public DemoDataExecutor(UserService userService, DemoProperties demoProperties,
                            CategoryService categoryService, HabitService habitService) {
        this.userService = userService;
        this.demoProperties = demoProperties;
        this.categoryService = categoryService;
        this.habitService = habitService;
    }

    @Override
    public void run(String... args) {

        if (!demoProperties.isEnabled()) {
            System.out.println("Demodaten sind NOT ACTIVATED.... ");
            return;
        }

        System.out.println("Demodaten werden nun erstellt.... Zeit für ein Danke. - Gerne! :)");



        // DemoUser erstellen
        String username = "demo";
        String password = "demo";
        String description = "Demo User mit Habits, Kategorien und Streak";

        UserEntity user = userService.createUserIfUnique(
                new UserRegisterDTO(username, password, description)
        );




        // Steak erstellen - direkt auf 7 Tage
        user.setLoginStreak(7);
        // lastLoginDate auf heute setzen, damit Backend denkt, User war heute aktiv
        user.setLastLoginDate(LocalDate.now());
        // Speichern
        userService.updateStreakWhenAppOpen(user.getId());

        System.out.println("✅ Demo-Streak gesetzt: " + user.getLoginStreak() + " Tage");



        // Kategorien erstellen
        CategoryEntity health = categoryService.create("Health", user.getId());
        CategoryEntity work = categoryService.create("Work", user.getId());
        CategoryEntity hobby = categoryService.create("Hobby", user.getId());

        // Habits erstellen
        habitService.create(user.getId(), new HabitCreateDTO("Drink Water", health.getId(), FrequencyOfHabit.DAILY));
        habitService.create(user.getId(), new HabitCreateDTO("Exercise", health.getId(), FrequencyOfHabit.WEEKLY));

        habitService.create(user.getId(), new HabitCreateDTO("Emails", work.getId(), FrequencyOfHabit.DAILY));
        habitService.create(user.getId(), new HabitCreateDTO("Meetings", work.getId(), FrequencyOfHabit.WEEKLY));

        habitService.create(user.getId(), new HabitCreateDTO("Read", hobby.getId(), FrequencyOfHabit.DAILY));
        habitService.create(user.getId(), new HabitCreateDTO("Guitar Practice", hobby.getId(), FrequencyOfHabit.WEEKLY));


        System.out.println("✅ Kategorien und Habits erstellt");

    }
}
