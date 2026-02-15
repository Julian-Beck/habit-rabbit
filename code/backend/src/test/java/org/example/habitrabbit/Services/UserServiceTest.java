package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.*;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TrackerRepository trackerRepository;

    @Mock
    private HabitRepository habitRepository;

    @InjectMocks
    private UserService userService;

    private UserEntity testUser;

    @BeforeEach
    void setUp() {
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setName("Julian");
        testUser.setPasswordHash("Julian123");
        testUser.setLoginStreak(2);
        testUser.setLastLoginDate(LocalDate.now().minusDays(1));
    }

    @Test
    void createUserIfUnique_shouldCreate_whenValidAndUnique() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Jana");
        dto.setPassword("Jana123");

        when(userRepository.findByName("Jana")).thenReturn(Optional.empty());
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> {
            UserEntity u = inv.getArgument(0);
            u.setId(99L);
            return u;
        });

        UserEntity created = userService.createUserIfUnique(dto);

        assertNotNull(created);
        assertEquals(99L, created.getId());
        assertEquals("Jana", created.getName());
        assertEquals("Jana123", created.getPasswordHash());

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        assertEquals("Jana", captor.getValue().getName());
    }

    @Test
    void createUserIfUnique_shouldThrowValidation_whenDtoNull() {
        assertThrows(ValidationException.class, () -> userService.createUserIfUnique(null));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUserIfUnique_shouldThrowValidation_whenUsernameBlank() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("   ");
        dto.setPassword("x");

        assertThrows(ValidationException.class, () -> userService.createUserIfUnique(dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUserIfUnique_shouldThrowValidation_whenPasswordBlank() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Jana");
        dto.setPassword("   ");

        assertThrows(ValidationException.class, () -> userService.createUserIfUnique(dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUserIfUnique_shouldThrowConflict_whenUsernameExists() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Julian");
        dto.setPassword("x");

        when(userRepository.findByName("Julian")).thenReturn(Optional.of(testUser));

        assertThrows(ConflictException.class, () -> userService.createUserIfUnique(dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUserIfUnique_shouldThrowPersistence_whenSaveFails() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Jana");
        dto.setPassword("Jana123");

        when(userRepository.findByName("Jana")).thenReturn(Optional.empty());
        when(userRepository.save(any(UserEntity.class))).thenThrow(new RuntimeException("db down"));

        assertThrows(PersistenceException.class, () -> userService.createUserIfUnique(dto));
    }

    @Test
    void tryLogin_shouldReturnUserId_whenCredentialsValid() {
        when(userRepository.findByName("Julian")).thenReturn(Optional.of(testUser));

        long id = userService.tryLogin("Julian", "Julian123");

        assertEquals(1L, id);
    }

    @Test
    void tryLogin_shouldThrowValidation_whenUsernameBlank() {
        assertThrows(ValidationException.class, () -> userService.tryLogin(" ", "x"));
    }

    @Test
    void tryLogin_shouldThrowValidation_whenPasswordBlank() {
        assertThrows(ValidationException.class, () -> userService.tryLogin("Julian", " "));
    }

    @Test
    void tryLogin_shouldThrowUnauthorized_whenUserNotFound() {
        when(userRepository.findByName("Julian")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class, () -> userService.tryLogin("Julian", "Julian123"));
    }

    @Test
    void tryLogin_shouldThrowUnauthorized_whenPasswordWrong() {
        when(userRepository.findByName("Julian")).thenReturn(Optional.of(testUser));

        assertThrows(UnauthorizedException.class, () -> userService.tryLogin("Julian", "wrong"));
    }

    @Test
    void updatePassword_shouldSave_whenOldPasswordMatches() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        userService.updatePassword(1L, "Julian123", "newPwd");

        assertEquals("newPwd", testUser.getPasswordHash());
        verify(userRepository).save(testUser);
    }

    @Test
    void updatePassword_shouldThrowValidation_whenUserIdInvalid() {
        assertThrows(ValidationException.class, () -> userService.updatePassword(0L, "a", "b"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updatePassword_shouldThrowValidation_whenOldPasswordBlank() {
        assertThrows(ValidationException.class, () -> userService.updatePassword(1L, " ", "b"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updatePassword_shouldThrowValidation_whenNewPasswordBlank() {
        assertThrows(ValidationException.class, () -> userService.updatePassword(1L, "a", " "));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updatePassword_shouldThrowNotFound_whenUserMissing() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.updatePassword(1L, "a", "b"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updatePassword_shouldThrowUnauthorized_whenOldPasswordWrong() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        assertThrows(UnauthorizedException.class, () -> userService.updatePassword(1L, "wrongOld", "newPwd"));
        verify(userRepository, never()).save(any());
        assertEquals("Julian123", testUser.getPasswordHash());
    }

    @Test
    void updatePassword_shouldThrowPersistence_whenSaveFails() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenThrow(new RuntimeException("db"));

        assertThrows(PersistenceException.class, () -> userService.updatePassword(1L, "Julian123", "newPwd"));
    }

    @Test
    void updateUser_shouldSave_whenUserExists() {
        // Hinweis: In deinem geposteten UserService wird aktuell nichts am User verändert.
        // Der Test prüft deshalb: user wird geladen und gespeichert.
        UserUpdateDTO dto = new UserUpdateDTO(); // falls dein DTO einen Konstruktor braucht: hier anpassen

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        UserEntity updated = userService.updateUser(1L, dto);

        assertNotNull(updated);
        verify(userRepository).save(testUser);
    }

    @Test
    void updateUser_shouldThrowValidation_whenUserIdInvalid() {
        UserUpdateDTO dto = new UserUpdateDTO();
        assertThrows(ValidationException.class, () -> userService.updateUser(0L, dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_shouldThrowValidation_whenDtoNull() {
        assertThrows(ValidationException.class, () -> userService.updateUser(1L, null));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_shouldThrowNotFound_whenUserMissing() {
        UserUpdateDTO dto = new UserUpdateDTO();
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.updateUser(1L, dto));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_shouldThrowPersistence_whenSaveFails() {
        UserUpdateDTO dto = new UserUpdateDTO();
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenThrow(new RuntimeException("db"));

        assertThrows(PersistenceException.class, () -> userService.updateUser(1L, dto));
    }

    @Test
    void deleteUserWithPasswordConfirmation_shouldDelete_whenPasswordMatches() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        // ensure void repository methods do not throw (Mockito mocks do nothing by default, but be explicit)
        doNothing().when(trackerRepository).deleteAllByUserId(1L);
        doNothing().when(habitRepository).deleteAllByUserId(1L);

        userService.deleteUserWithPasswordConfirmation(1L, "Julian123");

        verify(userRepository).delete(testUser);
    }

    @Test
    void deleteUserWithPasswordConfirmation_shouldThrowValidation_whenUserIdInvalid() {
        assertThrows(ValidationException.class, () -> userService.deleteUserWithPasswordConfirmation(0L, "x"));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void deleteUserWithPasswordConfirmation_shouldThrowValidation_whenPasswordBlank() {
        assertThrows(ValidationException.class, () -> userService.deleteUserWithPasswordConfirmation(1L, " "));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void deleteUserWithPasswordConfirmation_shouldThrowNotFound_whenUserMissing() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.deleteUserWithPasswordConfirmation(1L, "x"));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void deleteUserWithPasswordConfirmation_shouldThrowUnauthorized_whenPasswordWrong() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        assertThrows(UnauthorizedException.class, () -> userService.deleteUserWithPasswordConfirmation(1L, "wrong"));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void deleteUserWithPasswordConfirmation_shouldThrowPersistence_whenDeleteFails() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        doThrow(new RuntimeException("db")).when(userRepository).delete(testUser);

        assertThrows(PersistenceException.class, () -> userService.deleteUserWithPasswordConfirmation(1L, "Julian123"));
    }

    @Test
    void updateStreakWhenAppOpen_shouldNotSave_whenAlreadyLoggedToday() {
        testUser.setLastLoginDate(LocalDate.now());
        testUser.setLoginStreak(7);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserEntity result = userService.updateStreakWhenAppOpen(1L);

        assertEquals(7, result.getLoginStreak());
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateStreakWhenAppOpen_shouldSetTo1_whenFirstLoginEver() {
        testUser.setLastLoginDate(null);
        testUser.setLoginStreak(0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        UserEntity result = userService.updateStreakWhenAppOpen(1L);

        assertEquals(1, result.getLoginStreak());
        assertEquals(LocalDate.now(), result.getLastLoginDate());
        verify(userRepository).save(testUser);
    }

    @Test
    void updateStreakWhenAppOpen_shouldIncrement_whenLastLoginYesterday() {
        testUser.setLastLoginDate(LocalDate.now().minusDays(1));
        testUser.setLoginStreak(2);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        UserEntity result = userService.updateStreakWhenAppOpen(1L);

        assertEquals(3, result.getLoginStreak());
        assertEquals(LocalDate.now(), result.getLastLoginDate());
        verify(userRepository).save(testUser);
    }

    @Test
    void updateStreakWhenAppOpen_shouldResetTo0_whenInactive() {
        testUser.setLastLoginDate(LocalDate.now().minusDays(5));
        testUser.setLoginStreak(10);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        UserEntity result = userService.updateStreakWhenAppOpen(1L);

        assertEquals(0, result.getLoginStreak());
        assertEquals(LocalDate.now(), result.getLastLoginDate());
        verify(userRepository).save(testUser);
    }

    @Test
    void updateStreakWhenAppOpen_shouldThrowValidation_whenUserIdInvalid() {
        assertThrows(ValidationException.class, () -> userService.updateStreakWhenAppOpen(0L));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateStreakWhenAppOpen_shouldThrowNotFound_whenUserMissing() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.updateStreakWhenAppOpen(1L));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateStreakWhenAppOpen_shouldThrowPersistence_whenSaveFails() {
        testUser.setLastLoginDate(LocalDate.now().minusDays(1));
        testUser.setLoginStreak(2);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(UserEntity.class))).thenThrow(new RuntimeException("db"));

        assertThrows(PersistenceException.class, () -> userService.updateStreakWhenAppOpen(1L));
    }
}
