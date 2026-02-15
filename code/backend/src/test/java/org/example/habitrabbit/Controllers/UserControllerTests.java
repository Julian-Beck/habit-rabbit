package org.example.habitrabbit.Controllers;

import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Exceptions.ConflictException;
import org.example.habitrabbit.Exceptions.UnauthorizedException;
import org.example.habitrabbit.Services.CookieService;
import org.example.habitrabbit.Services.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTests {

    @Mock
    private UserService userService;

    @Mock
    private CookieService cookieService;

    @InjectMocks
    private UserController userController;

    @Test
    void registerUser_shouldReturn201_andMaskPassword() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Jana");
        dto.setPassword("Jana123");

        UserEntity created = new UserEntity();
        created.setName("Jana");
        created.setPasswordHash("hashed");

        when(userService.createUserIfUnique(dto)).thenReturn(created);

        ResponseEntity<UserEntity> response = userController.registerUser(dto);

        assertEquals(HttpStatus.CREATED.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Jana", response.getBody().getName());
        assertEquals("***", response.getBody().getPasswordHash(), "passwordHash must be masked");

        verify(userService).createUserIfUnique(dto);
        verifyNoInteractions(cookieService);
    }

    @Test
    void registerUser_shouldThrowConflict_whenUsernameExists() {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Jana");
        dto.setPassword("Jana123");

        when(userService.createUserIfUnique(dto))
                .thenThrow(new ConflictException("Username already exists"));

        assertThrows(ConflictException.class, () -> userController.registerUser(dto));

        verify(userService).createUserIfUnique(dto);
        verifyNoInteractions(cookieService);
    }

    @Test
    void login_shouldReturn200_setCookie_andReturnContentMap() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("Jana");
        dto.setPassword("Jana123");

        when(userService.tryLogin("Jana", "Jana123")).thenReturn(1L);
        when(cookieService.createCookie(1L)).thenReturn("abc");
        when(cookieService.getCookieConfiguration("abc", "/api/", true))
                .thenReturn("habitrabbit=abc; Path=/api/; HttpOnly; SameSite=Strict");

        ResponseEntity<Map<String, String>> response = userController.login(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.SET_COOKIE));
        assertEquals("Login successful!", response.getBody().get("content"));

        verify(userService).tryLogin("Jana", "Jana123");
        verify(cookieService).createCookie(1L);
        verify(cookieService).getCookieConfiguration("abc", "/api/", true);
    }

    @Test
    void login_shouldThrowUnauthorized_whenCredentialsInvalid() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("Jana");
        dto.setPassword("wrong");

        when(userService.tryLogin("Jana", "wrong"))
                .thenThrow(new UnauthorizedException("Invalid credentials"));

        assertThrows(UnauthorizedException.class, () -> userController.login(dto));

        verify(userService).tryLogin("Jana", "wrong");
        verify(cookieService, never()).createCookie(anyLong());
        verify(cookieService, never()).getCookieConfiguration(anyString(), anyString(), anyBoolean());
    }

    @Test
    void logout_shouldReturn200_setExpiredCookie_andReturnContentMap() {
        when(cookieService.requireUserId("cookie")).thenReturn(1L);

        ResponseEntity<Map<String, String>> response = userController.logout("cookie");

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.SET_COOKIE));
        assertEquals("Logged out successfully!", response.getBody().get("content"));

        // controller should always call deleteCookie
        verify(cookieService).requireUserId("cookie");
        verify(cookieService).deleteCookie("cookie");
        verifyNoInteractions(userService);

        // optional: check the expired cookie pattern (not too strict)
        String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.contains("Max-Age=0"));
    }

    @Test
    void logout_shouldThrowUnauthorized_whenCookieInvalid() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid session"));

        assertThrows(UnauthorizedException.class, () -> userController.logout("cookie"));

        verify(cookieService).requireUserId("cookie");
        verify(cookieService, never()).deleteCookie(anyString());
        verifyNoInteractions(userService);
    }

    @Test
    void deleteUser_shouldReturn200_setExpiredCookie_andReturnMessage() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("Jana"); // username not used in controller for delete
        dto.setPassword("Jana123");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);

        ResponseEntity<String> response = userController.deleteUser("cookie", dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Deleted successfully!", response.getBody());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.SET_COOKIE));

        verify(cookieService).requireUserId("cookie");
        verify(userService).deleteUserWithPasswordConfirmation(1L, "Jana123");
        verify(cookieService).deleteCookie("cookie");

        String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.contains("Max-Age=0"));
    }

    @Test
    void deleteUser_shouldThrowUnauthorized_whenCookieInvalid() {
        UserLoginDTO dto = new UserLoginDTO();
        dto.setPassword("Jana123");

        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class, () -> userController.deleteUser("cookie", dto));

        verify(cookieService).requireUserId("cookie");
        verify(userService, never()).deleteUserWithPasswordConfirmation(anyLong(), anyString());
        verify(cookieService, never()).deleteCookie(anyString());
    }

    @Test
    void updatePassword_shouldReturn200_whenOk() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("oldPwd");
        dto.setNewPassword("newPwd");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);

        ResponseEntity<String> response = userController.updatePassword("cookie", dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Password updated successfully!", response.getBody());

        verify(cookieService).requireUserId("cookie");
        verify(userService).updatePassword(1L, "oldPwd", "newPwd");
    }

    @Test
    void updatePassword_shouldThrowUnauthorized_whenCookieInvalid() {
        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("oldPwd");
        dto.setNewPassword("newPwd");

        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class, () -> userController.updatePassword("cookie", dto));

        verify(cookieService).requireUserId("cookie");
        verifyNoInteractions(userService);
    }

    @Test
    void update_shouldReturn200_andMaskPassword() {
        UserUpdateDTO dto = new UserUpdateDTO();

        UserEntity updated = new UserEntity();
        updated.setName("Jana2");
        updated.setPasswordHash("hashed_pwd");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(userService.updateUser(1L, dto)).thenReturn(updated);

        ResponseEntity<UserEntity> response = userController.update("cookie", dto);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Jana2", response.getBody().getName());
        assertEquals("***", response.getBody().getPasswordHash(), "passwordHash must be masked");

        verify(cookieService).requireUserId("cookie");
        verify(userService).updateUser(1L, dto);
    }

    @Test
    void update_shouldThrowUnauthorized_whenCookieInvalid() {
        UserUpdateDTO dto = new UserUpdateDTO();

        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class, () -> userController.update("cookie", dto));

        verify(cookieService).requireUserId("cookie");
        verifyNoInteractions(userService);
    }

    @Test
    void getUser_shouldReturn200_andMaskPassword() {
        UserEntity user = new UserEntity();
        user.setName("Jana");
        user.setPasswordHash("hashed");

        when(cookieService.requireUserId("cookie")).thenReturn(1L);
        when(userService.updateStreakWhenAppOpen(1L)).thenReturn(user);

        ResponseEntity<UserEntity> response = userController.getUser("cookie");

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Jana", response.getBody().getName());
        assertEquals("***", response.getBody().getPasswordHash(), "passwordHash must be masked");

        verify(cookieService).requireUserId("cookie");
        verify(userService).updateStreakWhenAppOpen(1L);
    }

    @Test
    void getUser_shouldThrowUnauthorized_whenCookieInvalid() {
        when(cookieService.requireUserId("cookie"))
                .thenThrow(new UnauthorizedException("invalid"));

        assertThrows(UnauthorizedException.class, () -> userController.getUser("cookie"));

        verify(cookieService).requireUserId("cookie");
        verifyNoInteractions(userService);
    }
}
