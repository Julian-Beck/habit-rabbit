package org.example.habitrabbit.IntegrationTests;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.habitrabbit.DTOs.CategoryCreateDTO;
import org.example.habitrabbit.DTOs.CategoryUpdateDTO;
import org.example.habitrabbit.Entities.CategoryEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.example.habitrabbit.Repositories.CategoryRepository;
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

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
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

        testUser = new UserEntity();
        testUser.setName("Ronaldo");
        testUser.setPasswordHash("Ronaldo123");
        testUser = userRepository.save(testUser);

        String rawToken = cookieService.createCookie(testUser.getId());
        cookieForAuthentication = "habitrabbit=" + rawToken;
    }

    @Test
    public void testCreateCategory_saveCategoryInDB() throws Exception {
        CategoryCreateDTO createDTO = new CategoryCreateDTO();
        createDTO.setName("studies");

        mockMvc.perform(post("/api/category/create")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("studies"));

        boolean exists = categoryRepository.findAll().stream()
                .anyMatch(c -> "studies".equals(c.getName())
                        && c.getUser() != null
                        && testUser.getId().equals(c.getUser().getId()));
        assertTrue(exists, "Category should have been saved correctly into database for test user.");
    }

    @Test
    public void testCreateCategory_withoutAuthentication_returnsUnauthorized() throws Exception {
        CategoryCreateDTO createDTO = new CategoryCreateDTO();
        createDTO.setName("unauthorized category");

        mockMvc.perform(post("/api/category/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isUnauthorized());
    }
    @Test
    public void testCreateCategory_blankName_returnsBadRequestWMessage() throws Exception {
        CategoryCreateDTO createDTO = new CategoryCreateDTO();
        createDTO.setName("  "); //empty name

        mockMvc.perform(post("/api/category/create")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("must not be blank"));
    }
    @Test
    public void testCreateCategory_nameAlreadyExists_returnsConflict() throws Exception {
        CategoryEntity existing = new CategoryEntity();
        existing.setName("Duplicate");
        existing.setUser(testUser);
        categoryRepository.save(existing);

        CategoryCreateDTO createDTO = new CategoryCreateDTO();
        createDTO.setName("Duplicate");

        mockMvc.perform(post("/api/category/create")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Category name already exists"));
    }


    @Test
    public void testGetAllCategory_returnsUserCategoriesThatAlreadyExist() throws Exception {
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setName("studies");
        categoryEntity.setUser(testUser);
        categoryRepository.save(categoryEntity);

        // Controller liefert Set -> Reihenfolge ist nicht garantiert -> NICHT $[0] prüfen
        mockMvc.perform(get("/api/category/all")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[*].name", hasItem("studies")));

        boolean exists = categoryRepository.findAll().stream()
                .anyMatch(c -> "studies".equals(c.getName())
                        && c.getUser() != null
                        && testUser.getId().equals(c.getUser().getId()));
        assertTrue(exists, "Category should exist for test user");
    }

    @Test
    public void testGetAllCategory_whenNoneExist_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/category/all")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }


    @Test
    public void testUpdateCategory() throws Exception {
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setName("already existing category");
        categoryEntity.setUser(testUser);
        categoryEntity = categoryRepository.save(categoryEntity);

        CategoryUpdateDTO updateDto = new CategoryUpdateDTO();
        updateDto.setName("updated category name");

        mockMvc.perform(put("/api/category/update/" + categoryEntity.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("updated category name"));

        CategoryEntity updatedCategory = categoryRepository.findById(categoryEntity.getId()).orElseThrow();
        assertEquals("updated category name", updatedCategory.getName(), "category name should be updated in DB");
    }

    @Test
    public void testUpdateCategory_notFound_returnsNotFound() throws Exception {
        CategoryUpdateDTO updateDto = new CategoryUpdateDTO();
        updateDto.setName("new name");

        mockMvc.perform(put("/api/category/update/999")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdatedCategory_notOwnedByUser_returnsForbidden() throws Exception {
        UserEntity otherUser = new UserEntity();
        otherUser.setName("Julian");
        otherUser.setPasswordHash("Julian123");
        otherUser = userRepository.save(otherUser);

        CategoryEntity category = new CategoryEntity();
        category.setName("PrivateCategory");
        category.setUser(otherUser);
        category = categoryRepository.save(category);

        CategoryUpdateDTO updateDto = new CategoryUpdateDTO();
        updateDto.setName("Hacked");

        mockMvc.perform(put("/api/category/update/" + category.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Not owner of category " + category.getId()));
    }


    @Test
    public void testDeleteCategory_removeCategoryFromDB() throws Exception {
        CategoryEntity testCategory = new CategoryEntity();
        testCategory.setName("Older Category to delete");
        testCategory.setUser(testUser);
        testCategory = categoryRepository.save(testCategory);

        mockMvc.perform(delete("/api/category/" + testCategory.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isNoContent());

        assertTrue(categoryRepository.findById(testCategory.getId()).isEmpty(),
                "Category should be removed from database and not exist after delete");
    }

    @Test
    public void testDeleteCategory_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/category/999999")
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteCategory_otherUserCategory_returnsForbidden() throws Exception {
        UserEntity otherUser = new UserEntity();
        otherUser.setName("Julian");
        otherUser.setPasswordHash("Julian123");
        otherUser = userRepository.save(otherUser);

        CategoryEntity category = new CategoryEntity();
        category.setName("foreign category delete");
        category.setUser(otherUser);
        category = categoryRepository.save(category);

        mockMvc.perform(delete("/api/category/" + category.getId())
                        .header(HttpHeaders.COOKIE, cookieForAuthentication))
                .andExpect(status().isForbidden());
    }
}





