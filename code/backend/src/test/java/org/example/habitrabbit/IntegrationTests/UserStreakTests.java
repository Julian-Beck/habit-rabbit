package org.example.habitrabbit.IntegrationTests;

import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserStreakTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private UserEntity testUser;

    @BeforeEach
    void setup() {
        habitRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new UserEntity();
        testUser.setName("testuser");
        testUser.setPasswordHash("1234");
        testUser.setLoginStreak(3);
        testUser.setLastLoginDate(LocalDate.now().minusDays(1));

        testUser.setCategories(new HashSet<>());
        testUser.setHabits(new HashSet<>());

        testUser = userRepository.save(testUser);
    }


    //  STREAK +1 wenn gestern aktiv
    @Test
    void streakIncreasesWhenActiveYesterday() {
        UserEntity updated = userService.updateStreakWhenAppOpen(testUser.getId());

        assertNotNull(updated, "Service should return updated user");
        assertEquals(4, updated.getLoginStreak(),"Streak should increase by 1");
        assertEquals(LocalDate.now(), updated.getLastLoginDate(),"last login date should update to today");
    }

    //  STREAK auf 0  wenn Tag verpasst
    @Test
    void streakResetsWhenDayMissed() {
        testUser.setLastLoginDate(LocalDate.now().minusDays(2));
        testUser.setLoginStreak(5);
        userRepository.save(testUser);

        UserEntity updated = userService.updateStreakWhenAppOpen(testUser.getId());

        assertEquals(0, updated.getLoginStreak(),"Streak shoul reset to 0 if day is missed");
        assertEquals(LocalDate.now(), updated.getLastLoginDate(),"last login should update to today");
    }

    //  keine änderung wenn heute schon aktiv
    @Test
    void streakDoesNotChangeWhenAlreadyActiveToday() {
        testUser.setLastLoginDate(LocalDate.now());
        testUser.setLoginStreak(7);
        userRepository.save(testUser);

        UserEntity updated = userService.updateStreakWhenAppOpen(testUser.getId());

        assertEquals(7, updated.getLoginStreak(),"streak should be the same");
        assertEquals(LocalDate.now(), updated.getLastLoginDate(),"last login date should be today");
    }
}
