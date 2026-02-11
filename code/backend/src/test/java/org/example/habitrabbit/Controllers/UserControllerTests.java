package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTests {
    /**
     * Unit tests for usercontroller
     * tests only the controller logic
     * service is mocked
     * cookie service is mocked statically
     */

    @Mock
    private UserService userService;
    private MockedStatic<CookieService> cookieMock;
    private CookieService cookieService;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    public void setUp() {
        cookieMock = mockStatic(CookieService.class);
        cookieService = mock(CookieService.class);
        cookieMock.when(CookieService::getInstance).thenReturn(cookieService);
    }

    @AfterEach
    public void tearDown() {
        cookieMock.close();
    }

    @Test
    public void testRegisterUser_return200() {
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("Jana");
        registerDTO.setPassword("Jana123");

        UserEntity testUser = new UserEntity();
        testUser.setName("Jana");
        testUser.setPasswordHash("hashed_Jana123");

        when(userService.createUserIfUnique(registerDTO)).thenReturn(testUser);

        ResponseEntity<UserEntity> response = userController.registerUser(registerDTO);

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200 OK if succesfully registered");
        assertNotNull(response.getBody(), "response should not be null");
        assertEquals("Jana", response.getBody().getName(), "username should be Jana");
        assertEquals("***", response.getBody().getPasswordHash(), "password should be shown with **");

    }

    @Test
    public void testRegisterUser_return400() {
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        when(userService.createUserIfUnique(registerDTO)).thenReturn(null);

        ResponseEntity<UserEntity> response = userController.registerUser(registerDTO);

        assertEquals(400, response.getStatusCodeValue(), "statuscode should be 400 if username not unique --> user coud not be created");

    }

    @Test
    public void testDeleteUser_return200() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("Jana");
        loginDTO.setPassword("Jana123");

        UserEntity testUser = new UserEntity();

        when(userService.tryLogin(loginDTO.getUsername(), loginDTO.getPassword())).thenReturn(1L);
        when(userService.deleteUserIfExist(1L)).thenReturn(testUser);
        when(cookieService.deleteCookie("cookie")).thenReturn(true);

        ResponseEntity<String> response = userController.deleteUser("cookie", loginDTO);

        assertEquals(200, response.getStatusCodeValue(), "statuscode sjould be 200");
        assertEquals("Deleted successfully!", response.getBody());

    }

    @Test
    public void testDeleteUser_return400() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("Jana");
        loginDTO.setPassword("wrongPassword");

        when(userService.tryLogin("Jana", "wrongPassword")).thenReturn(null);
        ResponseEntity<String> response = userController.deleteUser("cookie", loginDTO);
        assertEquals(400, response.getStatusCodeValue(), "statuscode should be 400 if authentification fails");
    }


    @Test
    public void testLoginUser_return200AndCookie() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("Jana");
        loginDTO.setPassword("Jana123");

        when(userService.tryLogin("Jana", "Jana123")).thenReturn(1L);
        when(cookieService.createCookie(1L)).thenReturn("abc");
        when(cookieService.getCookieConfiguration("abc", "/api/", false)).thenReturn("habitrabbit=abc");

        ResponseEntity<String> response = userController.login(loginDTO);

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200 OK if logged in successfully");
        assertTrue(response.getHeaders().containsKey(HttpHeaders.SET_COOKIE), "setcookie header should beavailabe");
        assertTrue(response.getBody().contains("Login successful"));

    }

    @Test
    public void testLoginUser_return401() {
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("Jana");
        loginDTO.setPassword("wrongPassword");

        when(userService.tryLogin("Jana", "wrongPassword")).thenReturn(null);
        ResponseEntity<String> response = userController.login(loginDTO);
        assertEquals(401, response.getStatusCodeValue(), "statuscode should be 401 if login failed");
        assertTrue(response.getBody().contains("Invalid"));
    }

    @Test
    public void testLogoutUser_return200() {
        when(cookieService.deleteCookie("cookie")).thenReturn(true);
        ResponseEntity<String> response = userController.logout("cookie");

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200 OK");
        assertEquals("Logged out successfully!", response.getBody(), "responce: user logged out successfully");
    }

    @Test
    public void testLogoutUser_return400() {
        when(cookieService.deleteCookie("cookie")).thenReturn(false);
        ResponseEntity<String> response = userController.logout("cookie");

        assertEquals(400, response.getStatusCodeValue(), "statuscode should be 400 if cookie does not exists");

    }

    @Test
    public void testUpdatePassword_return200() {
        UpdatePasswordDTO updatePasswordDTO = new UpdatePasswordDTO();
        updatePasswordDTO.setOldPassword("oldPwd");
        updatePasswordDTO.setNewPassword("newPwd");

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(userService.updatePassword(1L, updatePasswordDTO.getOldPassword(), updatePasswordDTO.getNewPassword())).thenReturn(true);

        ResponseEntity<String> response = userController.updatePassword("cookie", updatePasswordDTO);

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200 OK if pwd could be changed");

    }

    @Test
    public void testUpdatePassword_return401() {
        UpdatePasswordDTO updatePasswordDTO = new UpdatePasswordDTO();

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(null);

        ResponseEntity<String> response = userController.updatePassword("cookie", updatePasswordDTO);

        assertEquals(401, response.getStatusCodeValue(), "statuscode should be 401 if cookie is invalid");

    }

    @Test
    public void testUpdate_return200(){
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        UserEntity updatedTestUser = new UserEntity();
        updatedTestUser.setName("Jana2");
        updatedTestUser.setPasswordHash("hashed_pwd");

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(userService.updateUser(1L, updateDTO)).thenReturn(updatedTestUser);

        ResponseEntity<UserEntity> response = userController.update("cookie", updateDTO);

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200 OK");
        assertEquals("***", response.getBody().getPasswordHash());
        assertEquals("Jana2", response.getBody().getName());

    }

    @Test
    public void testUpdate_return401(){
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(null);

        ResponseEntity<UserEntity> response = userController.update("cookie", updateDTO);

        assertEquals(401, response.getStatusCodeValue(),"statuscode should be 401 if cookie is invalid");

    }


    @Test
    public void testGetUser_return200() {
        UserEntity userEntity = new UserEntity();
        userEntity.setName("Jana");
        userEntity.setPasswordHash("hashed_Jana123");

        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(userService.updateStreakWhenAppOpen(1L)).thenReturn(userEntity);

        ResponseEntity<UserEntity> response = userController.getUser("cookie");

        assertEquals(200, response.getStatusCodeValue(), "statuscode should be 200 OK when user found");
        assertEquals("***", response.getBody().getPasswordHash(), "password should be shown with **");

    }

    @Test
    public void testGetUser_return401() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(null);

        ResponseEntity<UserEntity> response = userController.getUser("cookie");

        assertEquals(401, response.getStatusCodeValue(), "statuscode should be 401 if cookie is invalid");
    }

    @Test
    public void testGetUser_return404() {
        when(cookieService.getUserIdIfActive("cookie")).thenReturn(1L);
        when(userService.updateStreakWhenAppOpen(1L)).thenReturn(null);

        ResponseEntity<UserEntity> response = userController.getUser("cookie");

        assertEquals(404, response.getStatusCodeValue(), "statuscode should be 404 if cookie is invalid");

    }

    @Test
    public void testGetAllUsers_return200() {
        when(userService.findAllUser()).thenReturn(List.of(new UserEntity()));

        ResponseEntity<List<UserEntity>> response = userController.getAllUsers();
        assertEquals(200, response.getStatusCodeValue(), "Statuscode should be 200 if user exists");
        assertFalse(response.getBody().isEmpty(), "response user list should not be empty");
    }

    @Test
    public void testGetAllUsers_return400() {
        when(userService.findAllUser()).thenReturn(List.of());

        ResponseEntity<List<UserEntity>> response = userController.getAllUsers();
        assertEquals(400, response.getStatusCodeValue(), "statuscode should be 400 if user exists");
    }

}
