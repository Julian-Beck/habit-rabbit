package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    //zum simulieren der schnittstelle zur db --> fake onjekt
    private UserRepository userRepository;

    @InjectMocks
    //erstellt echte instanz von userservice
    private UserService userService;

    private UserEntity testUser;

    @BeforeEach
    public void setUp() {
        //erstellt ein Standart-test objekt
        testUser = new UserEntity();
        testUser.setId(1L);
        testUser.setName("Julian");
        testUser.setPasswordHash("Julian123");
        testUser.setDescription("desc");
        testUser.setLoginStreak(2);
        testUser.setLastLoginDate((LocalDate.now().minusDays(1)));

    }

    @Test
    public void testFindUserById_ifUserExists() {
       //arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        //act wir rufen echte methode aus service auf
        UserEntity foundUser = userService.findUserById(1L);
        //assert
        assertNotNull(foundUser, "User should be returned when found");
        assertEquals("Julian", foundUser.getName(), "Username should match (Julian)");

    }

    @Test
    public void testFindUserById_ifUserDoesNotExist() {
        when(userRepository.findById(1l)).thenReturn(Optional.empty());

        UserEntity foundUser = userService.findUserById(1l);

        assertNull(foundUser, "foundUser should be null when user does not exist");
    }

    @Test
    public void testFindAlUser() {
        when(userRepository.findAll()).thenReturn(List.of(testUser));

        List<UserEntity> allUsers = userService.findAllUser();
        assertNotNull(allUsers);
        assertEquals(1,allUsers.size(),"there should only be one user");
        assertEquals("Julian", allUsers.get(0).getName(), "Username should match (Julian)");

        //ggf noch user einfügen und gucken ob sich zahl ändert

    }

    @Test
    public void testCreateUserIfUnique() {
        //dto simuliert daten vom client
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUsername("Jana");
        userRegisterDTO.setPassword("Jana123");
        userRegisterDTO.setDescription("Jana's desc");

        when(userRepository.findByName("Jana")).thenReturn(Optional.empty());

        UserEntity newUser = userService.createUserIfUnique(userRegisterDTO);

        assertNotNull(newUser, "new user should not be null");
        assertEquals("Jana", newUser.getName(), "Username should be set correctly");

        //beweis dass save wirklich aufgerufen wurde
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    public void testCreateUserIfNotUnique_usernameAlreadyExists() {
        String name = "Julian";
        when(userRepository.findByName(name)).thenReturn(Optional.of(testUser));

        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUsername(name); //using same variable as before

        UserEntity newUser = userService.createUserIfUnique(userRegisterDTO);

        assertNull(newUser, "UserEntity should be null when user already exists");
        //prüft dass save() Mehtode nicht aufgerufen wird
        verify(userRepository, never()).save(any());
    }

    @Test
    public void testTryLoginIfSuccessful() {

        when(userRepository.findByName("Julian")).thenReturn(Optional.of(testUser));

        Long reesultId = userService.tryLogin("Julian", "Julian123");

        assertEquals(testUser.getId(), reesultId, "Reesult id should be same as the set Id");
    }

    @Test
    public void testTryLoginIfWrongPassword() {

        when(userRepository.findByName("Julian")).thenReturn(Optional.of(testUser));

        Long resultId = userService.tryLogin("Julian", "JuliansWrongPwd");

        assertNull(resultId, "Result id should be null when pwd is wrong");
    }

    @Test
    public void testDeleteUserIfExists() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        userService.deleteUserIfExist(testUser.getId());
        verify(userRepository).delete(testUser);
    }

    @Test
    public void testDeleteUserIfNotExists() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.empty());
        userService.deleteUserIfExist(testUser.getId());
        verify(userRepository, never()).delete(any());
    }

    @Test
    public void testUpdatePasswordIfOldPwdMatch() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        boolean resultOfChange = userService.updatePassword(testUser.getId(), testUser.getPasswordHash(), "newPwdOfJulian");

        assertTrue(resultOfChange, "Password update should return true with correct old password");
        assertEquals("newPwdOfJulian", testUser.getPasswordHash(), "Password should be updated correctly");
        verify(userRepository).save(testUser);
    }

    @Test
    public void testUpdatePasswordIfOldPwdWrong() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        boolean resultOfChange = userService.updatePassword(testUser.getId(),"wrongOldPwd", "newPwdOfJulian");

        assertFalse(resultOfChange, "Password update should fail with wrong old password");
        verify(userRepository, never()).save(any());
    }

    @Test
    public void testUpdateUserIfExists() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        UserUpdateDTO userUpdateDTO = new UserUpdateDTO("new description");
        UserEntity updatedUser = userService.updateUser(testUser.getId(), userUpdateDTO);

        assertNotNull(updatedUser, "updated user should not be null");
        assertEquals("new description", updatedUser.getDescription(), "Description should be updated correctly");
        verify(userRepository).save(testUser);
    }

    @Test
    public void updateStreakWhenAppOpen() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        UserEntity streakUpdate = userService.updateStreakWhenAppOpen(testUser.getId());

        assertEquals(3, streakUpdate.getLoginStreak(), "Streak should be updated correctly");
        verify(userRepository).save(testUser);
    }

    @Test
    public void updareStreakIfUserWasInactive() {
        testUser.setLastLoginDate(LocalDate.now().minusDays(5));
        testUser.setLoginStreak(10);

        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        UserEntity streakChange = userService.updateStreakWhenAppOpen(testUser.getId());

        assertEquals(0, streakChange.getLoginStreak(),"Streak should be reset to 0 (in case inactive)" );
        //TODO BEI STREAK SCHAUEN ENTWEDER BEI BEGINN AUF 1 ODER 0 NICHT BEIDES
    }

}
