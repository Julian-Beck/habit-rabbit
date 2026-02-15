package org.example.habitrabbit.IntegrationTests;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.DTOs.HabitCreateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.FrequencyOfHabit;
import org.example.habitrabbit.Entities.HabitEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
import org.example.habitrabbit.Repositories.UserRepository;
import org.example.habitrabbit.Services.CookieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional

public class CategoryIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CookieService cookieService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserEntity testUser;
    private String cookieForAuthentication;

    @BeforeEach
    public void setUp() {
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        //user as owner of categories
        testUser = new UserEntity();
        testUser.setName("Ronaldo");
        testUser.setPasswordHash(("Ronaldo123"));
        testUser = userRepository.save(testUser);

        //cookie so controller lets us in
        String rawToken = cookieService.createCookie(testUser.getId());
        cookieForAuthentication = "habitrabbit=" + rawToken;
    }

    @Test
    public void testCreateCategory_saveCategoryInDB() throws Exception {
        CategoryCreateDTO createDTO = new CategoryCreateDTO();
        createDTO.setName("studies");

        mockMvc.perform((post("/api/category/create"))
                        .header("Cookie", cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("studies"));

        boolean exists = categoryRepository.findAll().stream()
                .anyMatch(c -> c.getName().equals("studies") && c.getUser().getId().equals(testUser.getId()));
        assertTrue(exists, "Category should have been safed correctly into database for test user.");
    }

    @Test
    public void testGetAllCategory_returnsUserCategoriesThatAlreadyExist() throws Exception {
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setName("studies");
        categoryEntity.setUser(testUser);
        categoryRepository.save(categoryEntity);


        mockMvc.perform(get("/api/category/all")
                        .header("Cookie", cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("studies"));

        boolean exists = categoryRepository.findAll().stream()
                .anyMatch(c -> c.getName().equals("studies") && c.getUser().getId().equals(testUser.getId()));

        assertTrue(exists, "Category " +testUser.getCategories() +"should exist for test user");
    }

    @Test
    public void testUpdateCategory() throws Exception {
        //arranging already ecxisting category
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setName("already existing category");
        categoryEntity.setUser(testUser);
        categoryEntity = categoryRepository.save(categoryEntity);

        CategoryUpdateDTO updateDto = new CategoryUpdateDTO();
        updateDto.setName("updated category name");

        mockMvc.perform(put("/api/category/update/" + categoryEntity.getId())
                        .header("Cookie", cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("updated category name"));

        CategoryEntity updatedCategory = categoryRepository.findById(categoryEntity.getId()).orElseThrow();
        assertEquals("updated category name", updatedCategory.getName(), "category name should be updated in DB");
    }


    @Test
    public void testDeleteCategory_removeCategoryFromDB() throws Exception {
        CategoryEntity testCategory = new CategoryEntity();
        testCategory.setName("Older Category to delete");
        testCategory.setUser(testUser);
        testCategory = categoryRepository.save(testCategory);

        mockMvc.perform(delete("/api/category/" + testCategory.getId())
                        .header("Cookie", cookieForAuthentication))
                .andExpect(status().isNoContent());

        assertTrue(categoryRepository.findById(testCategory.getId()).isEmpty(),
                "Category should be removed from database and not exsist after delete");

    }
}





