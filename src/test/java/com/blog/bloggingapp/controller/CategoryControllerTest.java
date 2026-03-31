package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.repository.CategoryRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CategoryControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ObjectMapper objectMapper;

    private static Integer savedCategoryId;
    private static Integer deleteCategoryId;

    @Test
    @Order(1)
    @DisplayName("1. POST /api/categories → Create Technology category → 201 Created")
    void testCreateCategory() throws Exception {
        String body = """
                {
                    "categoryTitle": "Technology",
                    "categoryDescription": "All about tech, gadgets and programming",
                    "categoryStatus": "ACTIVE"
                }
                """;

        String response = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").exists())
                .andExpect(jsonPath("$.categoryTitle").value("Technology"))
                .andExpect(jsonPath("$.categoryStatus").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();

        savedCategoryId = objectMapper.readTree(response).get("categoryId").asInt();
        System.out.println("✅ Created Technology category with id: " + savedCategoryId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/categories → Create spare category for delete → 201 Created")
    void testCreateSpareCategory() throws Exception {
        String body = """
                {
                    "categoryTitle": "Spare Category",
                    "categoryDescription": "Will be deleted",
                    "categoryStatus": "ACTIVE"
                }
                """;

        String response = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        deleteCategoryId = objectMapper.readTree(response).get("categoryId").asInt();
        System.out.println("✅ Created spare category with id: " + deleteCategoryId);
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/categories → Get all categories → 200 OK")
    void testGetAllCategories() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[*].categoryTitle", hasItem("Technology")));

        System.out.println("✅ Got all categories");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/categories/{categoryId} → Get by id → 200 OK")
    void testGetCategoryById() throws Exception {
        mockMvc.perform(get("/api/categories/" + savedCategoryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(savedCategoryId))
                .andExpect(jsonPath("$.categoryTitle").value("Technology"));

        System.out.println("✅ Got category by id: " + savedCategoryId);
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/categories/{categoryId} → Non-existent → 404 Not Found")
    void testGetCategoryByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/categories/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Category not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for non-existent category");
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/categories/status/ACTIVE → Get by status → 200 OK")
    void testGetCategoriesByStatus() throws Exception {
        mockMvc.perform(get("/api/categories/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].categoryStatus", everyItem(is("ACTIVE"))));

        System.out.println("✅ Got categories by status ACTIVE");
    }

    @Test
    @Order(7)
    @DisplayName("7. GET /api/categories/search?keyword=Tech → Search → 200 OK")
    void testSearchCategories() throws Exception {
        mockMvc.perform(get("/api/categories/search").param("keyword", "Tech"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].categoryTitle",
                        everyItem(containsStringIgnoringCase("Tech"))));

        System.out.println("✅ Search returned categories containing 'Tech'");
    }

    @Test
    @Order(8)
    @DisplayName("8. PUT /api/categories/{categoryId} → Update → 200 OK")
    void testUpdateCategory() throws Exception {
        String body = """
                {
                    "categoryTitle": "Technology & Programming",
                    "categoryDescription": "Updated description",
                    "categoryStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/categories/" + savedCategoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId").value(savedCategoryId))
                .andExpect(jsonPath("$.categoryTitle").value("Technology & Programming"));

        System.out.println("✅ Category updated successfully");
    }

    @Test
    @Order(9)
    @DisplayName("9. PUT /api/categories/{categoryId} → Non-existent → 404 Not Found")
    void testUpdateCategoryNotFound() throws Exception {
        String body = """
                {
                    "categoryTitle": "Ghost",
                    "categoryStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/categories/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Category not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for update on non-existent category");
    }

    @Test
    @Order(10)
    @DisplayName("10. DELETE /api/categories/{categoryId} → Delete spare → 204 No Content")
    void testDeleteCategory() throws Exception {
        mockMvc.perform(delete("/api/categories/" + deleteCategoryId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare category with id: " + deleteCategoryId);
    }

    @Test
    @Order(11)
    @DisplayName("11. GET /api/categories/{categoryId} → Deleted → 404 Not Found")
    void testGetDeletedCategory() throws Exception {
        mockMvc.perform(get("/api/categories/" + deleteCategoryId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted category returns 404");
    }

    @Test
    @Order(12)
    @DisplayName("12. Final DB state → Technology exists, Spare deleted")
    void testFinalDatabaseState() {
        Assertions.assertTrue(
                categoryRepository.findByCategoryTitleContainingIgnoreCase("Technology").size() > 0);
        Assertions.assertEquals(0,
                categoryRepository.findByCategoryTitleContainingIgnoreCase("Spare Category").size());
        System.out.println("✅ Final DB state verified");
    }
}
