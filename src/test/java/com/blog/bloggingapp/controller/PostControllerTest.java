package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.*;
import com.blog.bloggingapp.repository.*;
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
public class PostControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PostRepository postRepository;
    @Autowired private BlogRepository blogRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private static Integer savedPostId;
    private static Integer deletePostId;
    private static Integer savedBlogId;

    @BeforeEach
    void setup() {
        if (savedBlogId == null) {
            Role role = roleRepository.findByRoleType("ADMIN")
                    .orElseGet(() -> roleRepository.save(
                            Role.builder().roleType("ADMIN").isActive(true).build()));
            User user = userRepository.findByEmail("hunain@gmail.com")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .role(role).firstName("Hunain").lastName("Shaikh")
                            .email("hunain@gmail.com").password("pass123")
                            .isApproved(true).isActive(true).build()));
            Blog blog = blogRepository.findByUserUserId(user.getUserId())
                    .stream().findFirst()
                    .orElseGet(() -> blogRepository.save(Blog.builder()
                            .user(user).blogTitle("My Tech Blog")
                            .blogDescription("Tech blog").blogStatus("ACTIVE").build()));
            savedBlogId = blog.getBlogId();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. POST /api/posts → Create post → 201 Created")
    void testCreatePost() throws Exception {
        String body = """
                {
                    "blog": { "blogId": %d },
                    "postTitle": "Introduction to Spring Boot",
                    "postSummary": "A quick intro to Spring Boot framework",
                    "postDescription": "Spring Boot makes it easy to create stand-alone applications",
                    "postStatus": "PUBLISHED",
                    "isCommentAllowed": true
                }
                """.formatted(savedBlogId);

        String response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postId").exists())
                .andExpect(jsonPath("$.postTitle").value("Introduction to Spring Boot"))
                .andExpect(jsonPath("$.postStatus").value("PUBLISHED"))
                .andExpect(jsonPath("$.isCommentAllowed").value(true))
                .andReturn().getResponse().getContentAsString();

        savedPostId = objectMapper.readTree(response).get("postId").asInt();
        System.out.println("✅ Created post with id: " + savedPostId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/posts → Create spare post for delete → 201 Created")
    void testCreateSparePost() throws Exception {
        String body = """
                {
                    "blog": { "blogId": %d },
                    "postTitle": "Spare Post",
                    "postSummary": "Will be deleted",
                    "postDescription": "Delete test post",
                    "postStatus": "DRAFT",
                    "isCommentAllowed": false
                }
                """.formatted(savedBlogId);

        String response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        deletePostId = objectMapper.readTree(response).get("postId").asInt();
        System.out.println("✅ Created spare post with id: " + deletePostId);
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/posts → Get all posts → 200 OK")
    void testGetAllPosts() throws Exception {
        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        System.out.println("✅ Got all posts");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/posts/{postId} → Get by id → 200 OK")
    void testGetPostById() throws Exception {
        mockMvc.perform(get("/api/posts/" + savedPostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.postId").value(savedPostId))
                .andExpect(jsonPath("$.postTitle").value("Introduction to Spring Boot"));

        System.out.println("✅ Got post by id: " + savedPostId);
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/posts/{postId} → Non-existent → 404 Not Found")
    void testGetPostByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/posts/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Post not found with id: 99999"));

        System.out.println("✅ Correctly returned 404");
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/posts/blog/{blogId} → Get posts by blog → 200 OK")
    void testGetPostsByBlog() throws Exception {
        mockMvc.perform(get("/api/posts/blog/" + savedBlogId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        System.out.println("✅ Got posts by blog id: " + savedBlogId);
    }

    @Test
    @Order(7)
    @DisplayName("7. GET /api/posts/status/PUBLISHED → Get by status → 200 OK")
    void testGetPostsByStatus() throws Exception {
        mockMvc.perform(get("/api/posts/status/PUBLISHED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].postStatus", everyItem(is("PUBLISHED"))));

        System.out.println("✅ Got posts by status PUBLISHED");
    }

    @Test
    @Order(8)
    @DisplayName("8. GET /api/posts/blog/{blogId}/status/DRAFT → Blog + Status filter → 200 OK")
    void testGetPostsByBlogAndStatus() throws Exception {
        mockMvc.perform(get("/api/posts/blog/" + savedBlogId + "/status/DRAFT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].postStatus", everyItem(is("DRAFT"))));

        System.out.println("✅ Got posts filtered by blog and status");
    }

    @Test
    @Order(9)
    @DisplayName("9. GET /api/posts/search?keyword=Spring → Search posts → 200 OK")
    void testSearchPosts() throws Exception {
        mockMvc.perform(get("/api/posts/search").param("keyword", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].postTitle",
                        everyItem(containsStringIgnoringCase("Spring"))));

        System.out.println("✅ Search returned posts containing 'Spring'");
    }

    @Test
    @Order(10)
    @DisplayName("10. PUT /api/posts/{postId} → Update post → 200 OK")
    void testUpdatePost() throws Exception {
        String body = """
                {
                    "postTitle": "Introduction to Spring Boot - Updated",
                    "postSummary": "Updated summary",
                    "postDescription": "Updated description",
                    "postStatus": "PUBLISHED",
                    "isCommentAllowed": true
                }
                """;

        mockMvc.perform(put("/api/posts/" + savedPostId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.postTitle")
                        .value("Introduction to Spring Boot - Updated"));

        System.out.println("✅ Post updated successfully");
    }

    @Test
    @Order(11)
    @DisplayName("11. PATCH /api/posts/{postId}/toggle-comments → Disable comments → false")
    void testToggleCommentsOff() throws Exception {
        mockMvc.perform(patch("/api/posts/" + savedPostId + "/toggle-comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isCommentAllowed").value(false));

        System.out.println("✅ Comments disabled — isCommentAllowed = false");
    }

    @Test
    @Order(12)
    @DisplayName("12. PATCH /api/posts/{postId}/toggle-comments → Re-enable comments → true")
    void testToggleCommentsOn() throws Exception {
        mockMvc.perform(patch("/api/posts/" + savedPostId + "/toggle-comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isCommentAllowed").value(true));

        System.out.println("✅ Comments re-enabled — isCommentAllowed = true");
    }

    @Test
    @Order(13)
    @DisplayName("13. DELETE /api/posts/{postId} → Delete spare post → 204 No Content")
    void testDeletePost() throws Exception {
        mockMvc.perform(delete("/api/posts/" + deletePostId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare post with id: " + deletePostId);
    }

    @Test
    @Order(14)
    @DisplayName("14. GET /api/posts/{postId} → Deleted post → 404 Not Found")
    void testGetDeletedPost() throws Exception {
        mockMvc.perform(get("/api/posts/" + deletePostId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted post returns 404");
    }

    @Test
    @Order(15)
    @DisplayName("15. Final DB state verification")
    void testFinalDatabaseState() {
        Assertions.assertTrue(postRepository.findByPostTitleContainingIgnoreCase("Spring Boot").size() > 0);
        Assertions.assertEquals(0, postRepository.findByPostTitleContainingIgnoreCase("Spare Post").size());
        System.out.println("✅ Final DB state verified");
    }
}
