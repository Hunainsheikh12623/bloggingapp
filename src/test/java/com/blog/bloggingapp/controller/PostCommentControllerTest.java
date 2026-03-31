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
@TestInstance(TestInstance.Lifecycle.PER_CLASS)  
public class PostCommentControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PostCommentRepository postCommentRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private BlogRepository blogRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private Integer savedCommentId;
    private Integer deleteCommentId;
    private Integer savedPostId;
    private Integer savedUserId;

    @BeforeAll
    void setup() {
        if (savedPostId == null) {
            Role role = roleRepository.findByRoleType("ADMIN")
                    .orElseGet(() -> roleRepository.save(
                            Role.builder().roleType("ADMIN").isActive(true).build()));
            User user = userRepository.findByEmail("hunain@gmail.com")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .role(role).firstName("Hunain").lastName("Shaikh")
                            .email("hunain@gmail.com").password("pass123")
                            .isApproved(true).isActive(true).build()));
            savedUserId = user.getUserId();
            Blog blog = blogRepository.findByUserUserId(user.getUserId())
                    .stream().findFirst()
                    .orElseGet(() -> blogRepository.save(Blog.builder()
                            .user(user).blogTitle("Test Blog")
                            .blogDescription("desc").blogStatus("ACTIVE").build()));
            Post post = postRepository.findByBlogBlogId(blog.getBlogId())
                    .stream().findFirst()
                    .orElseGet(() -> postRepository.save(Post.builder()
                            .blog(blog).postTitle("Test Post").postSummary("summary")
                            .postDescription("desc").postStatus("PUBLISHED")
                            .isCommentAllowed(true).build()));
            savedPostId = post.getPostId();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. POST /api/comments → Create comment → 201 Created")
    void testCreateComment() throws Exception {
        String body = """
                {
                    "post": { "postId": %d },
                    "user": { "userId": %d },
                    "comment": "Great article about Spring Boot!"
                }
                """.formatted(savedPostId, savedUserId);

        String response = mockMvc.perform(post("/api/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postCommentId").exists())
                .andExpect(jsonPath("$.comment").value("Great article about Spring Boot!"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andReturn().getResponse().getContentAsString();

        savedCommentId = objectMapper.readTree(response).get("postCommentId").asInt();
        System.out.println("✅ Created comment with id: " + savedCommentId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/comments → Create spare comment for delete → 201 Created")
    void testCreateSpareComment() throws Exception {
        String body = """
                {
                    "post": { "postId": %d },
                    "user": { "userId": %d },
                    "comment": "This comment will be deleted"
                }
                """.formatted(savedPostId, savedUserId);

        String response = mockMvc.perform(post("/api/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        deleteCommentId = objectMapper.readTree(response).get("postCommentId").asInt();
        System.out.println("✅ Created spare comment with id: " + deleteCommentId);
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/comments/post/{postId} → All comments on post → 200 OK")
    void testGetCommentsByPost() throws Exception {
        mockMvc.perform(get("/api/comments/post/" + savedPostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        System.out.println("✅ Got comments by post");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/comments/{commentId} → Get by id → 200 OK")
    void testGetCommentById() throws Exception {
        mockMvc.perform(get("/api/comments/" + savedCommentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.postCommentId").value(savedCommentId))
                .andExpect(jsonPath("$.comment").value("Great article about Spring Boot!"));

        System.out.println("✅ Got comment by id: " + savedCommentId);
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/comments/{commentId} → Non-existent → 404 Not Found")
    void testGetCommentByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/comments/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Comment not found with id: 99999"));

        System.out.println("✅ Correctly returned 404");
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/comments/user/{userId} → Comments by user → 200 OK")
    void testGetCommentsByUser() throws Exception {
        mockMvc.perform(get("/api/comments/user/" + savedUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        System.out.println("✅ Got comments by user");
    }

    @Test
    @Order(7)
    @DisplayName("7. PUT /api/comments/{commentId} → Update comment → 200 OK")
    void testUpdateComment() throws Exception {
        String body = """
                {
                    "comment": "Updated: Great article about Spring Boot!"
                }
                """;

        mockMvc.perform(put("/api/comments/" + savedCommentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comment")
                        .value("Updated: Great article about Spring Boot!"));

        System.out.println("✅ Comment updated successfully");
    }

    @Test
    @Order(8)
    @DisplayName("8. PATCH /api/comments/{commentId}/toggle-status → Hide comment → isActive = false")
    void testToggleCommentStatusOff() throws Exception {
        mockMvc.perform(patch("/api/comments/" + savedCommentId + "/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));

        System.out.println("✅ Comment hidden — isActive = false");
    }

    @Test
    @Order(9)
    @DisplayName("9. GET /api/comments/post/{postId}/active → Hidden comment not in active list")
    void testActiveCommentsAfterToggle() throws Exception {
        mockMvc.perform(get("/api/comments/post/" + savedPostId + "/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].isActive", everyItem(is(true))))
                .andExpect(jsonPath("$[*].postCommentId", not(hasItem(savedCommentId))));

        System.out.println("✅ Hidden comment excluded from active list");
    }

    @Test
    @Order(10)
    @DisplayName("10. PATCH /api/comments/{commentId}/toggle-status → Unhide → isActive = true")
    void testToggleCommentStatusOn() throws Exception {
        mockMvc.perform(patch("/api/comments/" + savedCommentId + "/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(true));

        System.out.println("✅ Comment unhidden — isActive = true");
    }

    @Test
    @Order(11)
    @DisplayName("11. DELETE /api/comments/{commentId} → Delete spare → 204 No Content")
    void testDeleteComment() throws Exception {
        mockMvc.perform(delete("/api/comments/" + deleteCommentId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare comment with id: " + deleteCommentId);
    }

    @Test
    @Order(12)
    @DisplayName("12. GET /api/comments/{commentId} → Deleted → 404 Not Found")
    void testGetDeletedComment() throws Exception {
        mockMvc.perform(get("/api/comments/" + deleteCommentId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted comment returns 404");
    }

    @Test
    @Order(13)
    @DisplayName("13. Final DB state verification")
    void testFinalDatabaseState() {
        Assertions.assertTrue(postCommentRepository.existsById(savedCommentId));
        Assertions.assertFalse(postCommentRepository.existsById(deleteCommentId));
        System.out.println("✅ Final DB state verified");
    }
}
