package org.example.habitrabbit.IntegrationTests;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.habitrabbit.DTOs.UpdatePasswordDTO;
import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.DTOs.UserUpdateDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.HabitRepository;
import org.example.habitrabbit.Repositories.TrackerRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.CookieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserIntegrationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CookieService cookieService;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private TrackerRepository trackerRepository;
    @Autowired private HabitRepository habitRepository;
    @Autowired private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        trackerRepository.deleteAll();
        habitRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }


    private String cookieForUser(long userId) {
        String rawToken = cookieService.createCookie(userId);
        return "habitrabbit=" + rawToken;
    }

    @Test
    void register_shouldCreateUserInDb_andMaskPasswordInResponse() throws Exception {
        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Jana");
        dto.setPassword("JanaPassword123");

        mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Jana"))
                .andExpect(jsonPath("$.passwordHash").value("***"));

        Optional<UserEntity> saved = userRepository.findByName("Jana");
        assertTrue(saved.isPresent());
        assertEquals("JanaPassword123", saved.get().getPasswordHash());
    }

    @Test
    void register_shouldReturn409_whenUsernameAlreadyExists() throws Exception {
        UserEntity existing = new UserEntity();
        existing.setName("Jana");
        existing.setPasswordHash("x");
        userRepository.save(existing);

        UserRegisterDTO dto = new UserRegisterDTO();
        dto.setUsername("Jana");
        dto.setPassword("AnotherPwd");

        mockMvc.perform(post("/api/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());
    }

    @Test
    void login_shouldReturnCookie_andSuccessBody() throws Exception {
        UserEntity u = new UserEntity();
        u.setName("Harshenee");
        u.setPasswordHash("pwd");
        userRepository.save(u);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("Harshenee");
        dto.setPassword("pwd");

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(jsonPath("$.content").value("Login successful!"));
    }

    @Test
    void login_shouldReturn401_whenWrongPassword() throws Exception {
        UserEntity u = new UserEntity();
        u.setName("Harshenee");
        u.setPasswordHash("CorrectPwd");
        userRepository.save(u);

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("Harshenee");
        dto.setPassword("WrongPwd");

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getUser_shouldReturnUser_andMaskPassword_whenAuthenticated() throws Exception {
        UserEntity u = new UserEntity();
        u.setName("Pool");
        u.setPasswordHash("123");
        u = userRepository.save(u);

        String cookie = cookieForUser(u.getId());

        mockMvc.perform(get("/api/user")
                        .header(HttpHeaders.COOKIE, cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pool"))
                .andExpect(jsonPath("$.passwordHash").value("***"));
    }

    @Test
    void logout_shouldReturn200_andExpireCookie_whenAuthenticated() throws Exception {
        UserEntity u = new UserEntity();
        u.setName("Pool");
        u.setPasswordHash("123");
        u = userRepository.save(u);

        String cookie = cookieForUser(u.getId());

        mockMvc.perform(post("/api/user/logout")
                        .header(HttpHeaders.COOKIE, cookie))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")))
                .andExpect(jsonPath("$.content").value("Logged out successfully!"));
    }

    @Test
    void updatePassword_shouldReturn200_whenOldPasswordCorrect() throws Exception {
        UserEntity u = new UserEntity();
        u.setName("Pool");
        u.setPasswordHash("oldPwd");
        u = userRepository.save(u);

        String cookie = cookieForUser(u.getId());

        UpdatePasswordDTO dto = new UpdatePasswordDTO();
        dto.setOldPassword("oldPwd");
        dto.setNewPassword("newPwd");

        mockMvc.perform(put("/api/user/updatePassword")
                        .header(HttpHeaders.COOKIE, cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Password updated successfully!"));

        UserEntity updated = userRepository.findById(u.getId()).orElseThrow();
        assertEquals("newPwd", updated.getPasswordHash());
    }

    @Test
    void update_shouldReturn200_whenDtoValid() throws Exception {
        UserEntity u = new UserEntity();
        u.setName("Pool");
        u.setPasswordHash("123");
        u = userRepository.save(u);

        String cookie = cookieForUser(u.getId());

        UserUpdateDTO dto = new UserUpdateDTO();
        dto.setDescription("hello");

        mockMvc.perform(put("/api/user/update")
                        .header(HttpHeaders.COOKIE, cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passwordHash").value("***"))
                .andExpect(jsonPath("$.name").value("Pool"));
    }


    @Test
    void delete_shouldDeleteUser_whenPasswordCorrect() throws Exception {
        UserEntity u = new UserEntity();
        u.setName("Pool");
        u.setPasswordHash("123");
        u = userRepository.save(u);

        String cookie = cookieForUser(u.getId());

        UserLoginDTO dto = new UserLoginDTO();
        dto.setUsername("Pool");
        dto.setPassword("123");

        mockMvc.perform(delete("/api/user")
                        .header(HttpHeaders.COOKIE, cookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")))
                .andExpect(content().string("Deleted successfully!"));

        assertTrue(userRepository.findById(u.getId()).isEmpty());
    }
}
