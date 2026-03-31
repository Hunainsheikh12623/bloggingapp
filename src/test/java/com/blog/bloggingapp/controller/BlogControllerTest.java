package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.Blog;
import com.blog.bloggingapp.entity.Role;
import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.repository.BlogRepository;
import com.blog.bloggingapp.repository.RoleRepository;
import com.blog.bloggingapp.repository.UserRepository;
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

@SuppressWarnings("unused")
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BlogControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private BlogRepository blogRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private static Integer savedBlogId;
    private static Integer deleteBlogId;
    private static Integer savedUserId;

    @BeforeEach
    void setup() {
        if (savedUserId == null) {
            Role role = roleRepository.findByRoleType("ADMIN")
                    .orElseGet(() -> roleRepository.save(
                            Role.builder().roleType("ADMIN").isActive(true).build()));
            User user = userRepository.findByEmail("hunain@gmail.com")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .role(role).firstName("Hunain").lastName("Shaikh")
                            .email("hunain@gmail.com").password("pass123")
                            .isApproved(true).isActive(true).build()));
            savedUserId = user.getUserId();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. POST /api/blogs → Create blog → 201 Created")
    void testCreateBlog() throws Exception {
        String body = """
                {
                    "user": { "userId": %d },
                    "blogTitle": "My Tech Blog",
                    "blogDescription": "A blog about technology and programming",
                    "blogStatus": "ACTIVE"
                }
                """.formatted(savedUserId);

        String response = mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.blogId").exists())
                .andExpect(jsonPath("$.blogTitle").value("My Tech Blog"))
                .andExpect(jsonPath("$.blogStatus").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();

        savedBlogId = objectMapper.readTree(response).get("blogId").asInt();
        System.out.println("✅ Created blog with id: " + savedBlogId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/blogs → Create spare blog for delete test → 201 Created")
    void testCreateSpareBlog() throws Exception {
        String body = """
                {
                    "user": { "userId": %d },
                    "blogTitle": "Spare Blog",
                    "blogDescription": "This will be deleted",
                    "blogStatus": "DRAFT"
                }
                """.formatted(savedUserId);

        String response = mockMvc.perform(post("/api/blogs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        deleteBlogId = objectMapper.readTree(response).get("blogId").asInt();
        System.out.println("✅ Created spare blog with id: " + deleteBlogId);
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/blogs → Get all blogs → 200 OK")
    void testGetAllBlogs() throws Exception {
        mockMvc.perform(get("/api/blogs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[*].blogTitle", hasItem("My Tech Blog")));

        System.out.println("✅ Got all blogs");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/blogs/{blogId} → Get blog by id → 200 OK")
    void testGetBlogById() throws Exception {
        mockMvc.perform(get("/api/blogs/" + savedBlogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blogId").value(savedBlogId))
                .andExpect(jsonPath("$.blogTitle").value("My Tech Blog"));

        System.out.println("✅ Got blog by id: " + savedBlogId);
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/blogs/{blogId} → Non-existent id → 404 Not Found")
    void testGetBlogByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/blogs/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Blog not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for non-existent blog");
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/blogs/user/{userId} → Get blogs by user → 200 OK")
    void testGetBlogsByUser() throws Exception {
        mockMvc.perform(get("/api/blogs/user/" + savedUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        System.out.println("✅ Got blogs by user id: " + savedUserId);
    }

    @Test
    @Order(7)
    @DisplayName("7. GET /api/blogs/status/{status} → Get blogs by status → 200 OK")
    void testGetBlogsByStatus() throws Exception {
        mockMvc.perform(get("/api/blogs/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].blogStatus", everyItem(is("ACTIVE"))));

        System.out.println("✅ Got blogs by status ACTIVE");
    }

    @Test
    @Order(8)
    @DisplayName("8. GET /api/blogs/search?keyword=Tech → Search blogs → 200 OK")
    void testSearchBlogs() throws Exception {
        mockMvc.perform(get("/api/blogs/search").param("keyword", "Tech"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].blogTitle",
                        everyItem(containsStringIgnoringCase("Tech"))));

        System.out.println("✅ Search returned blogs containing 'Tech'");
    }

    @Test
    @Order(9)
    @DisplayName("9. PUT /api/blogs/{blogId} → Update blog → 200 OK")
    void testUpdateBlog() throws Exception {
        String body = """
                {
                    "blogTitle": "My Updated Tech Blog",
                    "blogDescription": "Updated description",
                    "blogStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/blogs/" + savedBlogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blogId").value(savedBlogId))
                .andExpect(jsonPath("$.blogTitle").value("My Updated Tech Blog"));

        System.out.println("✅ Blog updated successfully");
    }

    @Test
    @Order(10)
    @DisplayName("10. PUT /api/blogs/{blogId} → Non-existent id → 404 Not Found")
    void testUpdateBlogNotFound() throws Exception {
        String body = """
                {
                    "blogTitle": "Ghost Blog",
                    "blogStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/blogs/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Blog not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for update on non-existent blog");
    }

    @Test
    @Order(11)
    @DisplayName("11. DELETE /api/blogs/{blogId} → Delete spare blog → 204 No Content")
    void testDeleteBlog() throws Exception {
        mockMvc.perform(delete("/api/blogs/" + deleteBlogId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare blog with id: " + deleteBlogId);
    }

    @Test
    @Order(12)
    @DisplayName("12. GET /api/blogs/{blogId} → Deleted blog → 404 Not Found")
    void testGetDeletedBlog() throws Exception {
        mockMvc.perform(get("/api/blogs/" + deleteBlogId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted blog returns 404");
    }

    @Test
    @Order(13)
    @DisplayName("13. Final DB state → My Updated Tech Blog exists, Spare Blog deleted")
    void testFinalDatabaseState() throws Exception {
        Assertions.assertTrue(blogRepository.findByBlogTitleContainingIgnoreCase("Updated Tech Blog").size() > 0);
        Assertions.assertEquals(0, blogRepository.findByBlogTitleContainingIgnoreCase("Spare Blog").size());
        System.out.println("✅ Final DB state verified");
    }
}
