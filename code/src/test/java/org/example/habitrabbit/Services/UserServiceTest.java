package org.example.habitrabbit.Services;

import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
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
        testUser.setLoginStreak(0);
        testUser.setLastLoginDate((LocalDate.now().minusDays(1)));

    }

    @Test
    public void testFindUserById_ifUserExists() {
       //arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        //act wir rufen echte methode aus service auf
        UserEntity foundUser = userService.findUserById(1L);
        //assert
        assertNotNull(foundUser, "found user should not be null");
        assertEquals("Julian", foundUser.getName(), "");

    }

    @Test
    public void testFindUserById_ifUserDoesNotExist() {
        when(userRepository.findById(1l)).thenReturn(Optional.empty());

        UserEntity foundUser = userService.findUserById(1l);

        assertNull(foundUser, "");
    }

    @Test
    public void testFindAlUser() {
        when(userRepository.findAll()).thenReturn(List.of(testUser));

        List<UserEntity> allUsers = userService.findAllUser();
        assertNotNull(allUsers);
        assertEquals(1,allUsers.size(),"there should only be one user");

        //ggf noch user einfügen und gucken ob sich zahl ändert

    }

    @Test
    public void testCreateUserIfUnique() {
        //dto simuliert daten vom client
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();
        userRegisterDTO.setUsername("Jana");
        userRegisterDTO.setPassword("Jana123");
        userRegisterDTO.setDescription("desc");

        when(userRepository.findByName("Jana")).thenReturn(Optional.empty());

        UserEntity newUser = userService.createUserIfUnique(userRegisterDTO);

        assertNotNull(newUser, "new user should not be null");
        assertEquals("Jana", newUser.getName(), "");

        //beweis dass save wirklich aufgerufen wurde
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    public void testCreateUserIfNotUnique() {
        when(userRepository.findByName("Julian")).thenReturn(Optional.of(testUser));
        UserRegisterDTO userRegisterDTO = new UserRegisterDTO();

        userRegisterDTO.setUsername("Julian");

        UserEntity newUser = userService.createUserIfUnique(userRegisterDTO);

        assertNull(newUser, "");

        //prüft dass save() Mehtode nicht aufgerufen wird
        verify(userRepository, never()).save(any());
    }

    @Test
    public void testTryLogin() {}

    @Test
    public void testDeleteUserIfExists() {}

    @Test
    public void testUpdateUserIfExists() {}

    @Test
    public void testUpdatePassword() {
    }


}
