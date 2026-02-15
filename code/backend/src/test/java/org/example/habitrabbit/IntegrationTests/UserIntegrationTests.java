package org.example.habitrabbit.IntegrationTests;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.habitrabbit.DTOs.UserLoginDTO;
import org.example.habitrabbit.DTOs.UserRegisterDTO;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc //mockmvc instance to simulate http requests
@Transactional
public class UserIntegrationTests {

    /*
    Integration Tests for user related features:
    tests ensure that weblayer, service, data (h2 database) work together correctly
     */

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    //@Test
//    public void testRegisterUser_shouldCreateUserInDB() throws Exception {
//        // create DTO with required registration fields
//        UserRegisterDTO registration = new UserRegisterDTO("Jana", "JanaPassword123", "learn for IT Security");
//
//        // post request to register endpoint
//        mockMvc.perform(post("/api/user/register")
//                        .contentType(MediaType.APPLICATION_JSON)
//                            //convert dto to json string and put it in request body
//                        .content(objectMapper.writeValueAsString(registration)))
//                        .andExpect(status().isOk());
//
//        // get user from db to see if actually saved
//        Optional<UserEntity> savedUser = userRepository.findByName("Jana");
//
//        assertTrue(savedUser.isPresent(),"user should be oresentin the database");
//        assertEquals("Jana", savedUser.get().getName(),"name should be Jana");
//        assertEquals("learn for IT Security", savedUser.get().getDescription());
//    }

    @Test
    public void testLoginUser_shouldReturnCookie() throws Exception {
        //  save testUser to db to prepare for login attempt
        UserEntity testUser = new UserEntity();
        testUser.setName("Harshenee");
        testUser.setPasswordHash("HarsheneePwd123hash");
        userRepository.save(testUser);

        //login request data
        UserLoginDTO login = new UserLoginDTO("Harshenee", "HarsheneePwd123hash");

        // simulate login request
        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(header().exists("Set-Cookie"));


    }}

//    @Test
//    public void testDeleteUser_removeUserFromDB() throws Exception {
//        // 1. User anlegen
//        UserEntity testUser = new UserEntity();
//        testUser.setName("Jana");
//        testUser.setPasswordHash("deleteJana123");
//        userRepository.save(testUser);
//
//        UserLoginDTO loginInfo = new UserLoginDTO("Jana", "deleteJana123");
//
//        //simulate delete request
//        mockMvc.perform(delete("/api/user")
//                        .header("Cookie", "")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(loginInfo)))
//                         .andExpect(status().isOk());
//
//        assertTrue(userRepository.findByName("Jana").isEmpty(),"user should be deleted");
//    }

//    @Test
//    public void testGetAllUsers_returnArray() throws Exception {
//        UserEntity testUser = new UserEntity();
//        testUser.setName("TestListUser");
//        testUser.setPasswordHash("123");
//        userRepository.save(testUser);
//        //get request to get all users
//        mockMvc.perform(get("/api/user/all"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$").isArray());
//    }
//}
