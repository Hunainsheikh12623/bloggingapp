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
public class PostAttachmentControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PostAttachmentRepository postAttachmentRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private BlogRepository blogRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private Integer savedAttachmentId;
    private Integer deleteAttachmentId;
    private Integer savedPostId;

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
            Blog blog = blogRepository.findByUserUserId(user.getUserId())
                    .stream().findFirst()
                    .orElseGet(() -> blogRepository.save(Blog.builder()
                            .user(user).blogTitle("Test Blog")
                            .blogDescription("desc").blogStatus("ACTIVE").build()));
            Post post = postRepository.findByBlogBlogId(blog.getBlogId())
                    .stream().findFirst()
                    .orElseGet(() -> postRepository.save(Post.builder()
                            .blog(blog).postTitle("Test Post").postSummary("s")
                            .postDescription("d").postStatus("PUBLISHED")
                            .isCommentAllowed(true).build()));
            savedPostId = post.getPostId();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. POST /api/attachments → Create attachment → 201 Created")
    void testCreateAttachment() throws Exception {
        String body = """
                {
                    "post": { "postId": %d },
                    "postAttachmentTitle": "Spring Boot Guide PDF",
                    "postAttachmentPath": "/uploads/spring-boot-guide.pdf",
                    "isActive": true
                }
                """.formatted(savedPostId);

        String response = mockMvc.perform(post("/api/attachments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postAttachmentId").exists())
                .andExpect(jsonPath("$.postAttachmentTitle").value("Spring Boot Guide PDF"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andReturn().getResponse().getContentAsString();

        savedAttachmentId = objectMapper.readTree(response).get("postAttachmentId").asInt();
        System.out.println("✅ Created attachment with id: " + savedAttachmentId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/attachments → Create spare for delete → 201 Created")
    void testCreateSpareAttachment() throws Exception {
        String body = """
                {
                    "post": { "postId": %d },
                    "postAttachmentTitle": "Spare Attachment",
                    "postAttachmentPath": "/uploads/spare.pdf",
                    "isActive": true
                }
                """.formatted(savedPostId);

        String response = mockMvc.perform(post("/api/attachments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        deleteAttachmentId = objectMapper.readTree(response).get("postAttachmentId").asInt();
        System.out.println("✅ Created spare attachment with id: " + deleteAttachmentId);
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/attachments/post/{postId} → All attachments → 200 OK")
    void testGetAttachmentsByPost() throws Exception {
        mockMvc.perform(get("/api/attachments/post/" + savedPostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        System.out.println("✅ Got all attachments for post");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/attachments/{attachmentId} → Get by id → 200 OK")
    void testGetAttachmentById() throws Exception {
        mockMvc.perform(get("/api/attachments/" + savedAttachmentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.postAttachmentId").value(savedAttachmentId))
                .andExpect(jsonPath("$.postAttachmentTitle").value("Spring Boot Guide PDF"));

        System.out.println("✅ Got attachment by id: " + savedAttachmentId);
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/attachments/{attachmentId} → Non-existent → 404 Not Found")
    void testGetAttachmentByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/attachments/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Attachment not found with id: 99999"));

        System.out.println("✅ Correctly returned 404");
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/attachments/post/{postId}/active → Active only → 200 OK")
    void testGetActiveAttachments() throws Exception {
        mockMvc.perform(get("/api/attachments/post/" + savedPostId + "/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].isActive", everyItem(is(true))));

        System.out.println("✅ Got active attachments");
    }

    @Test
    @Order(7)
    @DisplayName("7. PUT /api/attachments/{attachmentId} → Update → 200 OK")
    void testUpdateAttachment() throws Exception {
        String body = """
                {
                    "postAttachmentTitle": "Spring Boot Guide PDF - Updated",
                    "postAttachmentPath": "/uploads/spring-boot-guide-v2.pdf",
                    "isActive": true
                }
                """;

        mockMvc.perform(put("/api/attachments/" + savedAttachmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.postAttachmentTitle")
                        .value("Spring Boot Guide PDF - Updated"));

        System.out.println("✅ Attachment updated");
    }

    @Test
    @Order(8)
    @DisplayName("8. PATCH /api/attachments/{id}/toggle-status → Deactivate → isActive = false")
    void testToggleAttachmentOff() throws Exception {
        mockMvc.perform(patch("/api/attachments/" + savedAttachmentId + "/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));

        System.out.println("✅ Attachment deactivated");
    }

    @Test
    @Order(9)
    @DisplayName("9. GET /api/attachments/post/{postId}/active → Deactivated not in active list")
    void testDeactivatedNotInActiveList() throws Exception {
        mockMvc.perform(get("/api/attachments/post/" + savedPostId + "/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].postAttachmentId", not(hasItem(savedAttachmentId))));

        System.out.println("✅ Deactivated attachment excluded from active list");
    }

    @Test
    @Order(10)
    @DisplayName("10. PATCH /api/attachments/{id}/toggle-status → Reactivate → isActive = true")
    void testToggleAttachmentOn() throws Exception {
        mockMvc.perform(patch("/api/attachments/" + savedAttachmentId + "/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(true));

        System.out.println("✅ Attachment reactivated");
    }

    @Test
    @Order(11)
    @DisplayName("11. DELETE /api/attachments/{id} → Delete spare → 204 No Content")
    void testDeleteAttachment() throws Exception {
        mockMvc.perform(delete("/api/attachments/" + deleteAttachmentId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare attachment");
    }

    @Test
    @Order(12)
    @DisplayName("12. GET /api/attachments/{id} → Deleted → 404 Not Found")
    void testGetDeletedAttachment() throws Exception {
        mockMvc.perform(get("/api/attachments/" + deleteAttachmentId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted attachment returns 404");
    }

    @Test
    @Order(13)
    @DisplayName("13. Final DB state verification")
    void testFinalDatabaseState() {
        Assertions.assertTrue(postAttachmentRepository.existsById(savedAttachmentId));
        Assertions.assertFalse(postAttachmentRepository.existsById(deleteAttachmentId));
        System.out.println("✅ Final DB state verified");
    }
}
