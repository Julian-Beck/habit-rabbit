package org.example.habitrabbit.IntegrationTests;

import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserStreakTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    private UserEntity testUser;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();

        testUser = new UserEntity();
        testUser.setName("testuser");
        testUser.setPasswordHash("1234");
        testUser.setLoginStreak(3);
        testUser.setLastLoginDate(LocalDate.now().minusDays(1));

        testUser = userRepository.save(testUser);
    }

    //  STREAK +1 wenn gestern aktiv
    @Test
    void streakIncreasesWhenActiveYesterday() {
        UserEntity updated = userService.updateStreakWhenAppOpen(testUser.getId());

        assertNotNull(updated);
        assertEquals(4, updated.getLoginStreak());
        assertEquals(LocalDate.now(), updated.getLastLoginDate());
    }

    //  STREAK auf 0  wenn Tag verpasst
    @Test
    void streakResetsWhenDayMissed() {
        testUser.setLastLoginDate(LocalDate.now().minusDays(2));
        testUser.setLoginStreak(5);
        userRepository.save(testUser);

        UserEntity updated = userService.updateStreakWhenAppOpen(testUser.getId());

        assertEquals(0, updated.getLoginStreak());
        assertEquals(LocalDate.now(), updated.getLastLoginDate());
    }

    //  keine änderung wenn heute schon aktiv
    @Test
    void streakDoesNotChangeWhenAlreadyActiveToday() {
        testUser.setLastLoginDate(LocalDate.now());
        testUser.setLoginStreak(7);
        userRepository.save(testUser);

        UserEntity updated = userService.updateStreakWhenAppOpen(testUser.getId());

        assertEquals(7, updated.getLoginStreak());
        assertEquals(LocalDate.now(), updated.getLastLoginDate());
    }
}
