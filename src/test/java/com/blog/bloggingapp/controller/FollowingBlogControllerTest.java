package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.*;
import com.blog.bloggingapp.repository.*;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class FollowingBlogControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private FollowingBlogRepository followingBlogRepository;
    @Autowired private BlogRepository blogRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private static Integer savedFollowId;
    private static Integer savedUserId;
    private static Integer savedBlogId;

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
            Blog blog = blogRepository.findByUserUserId(user.getUserId())
                    .stream().findFirst()
                    .orElseGet(() -> blogRepository.save(Blog.builder()
                            .user(user).blogTitle("Tech Blog")
                            .blogDescription("desc").blogStatus("ACTIVE").build()));
            savedBlogId = blog.getBlogId();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. POST /api/follow/user/{id}/blog/{id} → Follow blog → 201 Created")
    void testFollowBlog() throws Exception {
        String response = mockMvc.perform(
                        post("/api/follow/user/" + savedUserId + "/blog/" + savedBlogId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.followId").exists())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();

        savedFollowId = objectMapper.readTree(response).get("followId").asInt();
        System.out.println("✅ Followed blog, followId: " + savedFollowId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST same follow again → Already following → 400 Bad Request")
    void testFollowBlogDuplicate() throws Exception {
        mockMvc.perform(
                        post("/api/follow/user/" + savedUserId + "/blog/" + savedBlogId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("User is already following this blog."));

        System.out.println("✅ Duplicate follow correctly rejected");
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/follow/{followId} → Get by id → 200 OK")
    void testGetFollowById() throws Exception {
        mockMvc.perform(get("/api/follow/" + savedFollowId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.followId").value(savedFollowId))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        System.out.println("✅ Got follow by id");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/follow/user/{userId}/blogs → Blogs followed by user → 200 OK")
    void testGetBlogsFollowedByUser() throws Exception {
        mockMvc.perform(get("/api/follow/user/" + savedUserId + "/blogs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        System.out.println("✅ Got blogs followed by user");
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/follow/blog/{blogId}/followers → Blog followers → 200 OK")
    void testGetFollowersByBlog() throws Exception {
        mockMvc.perform(get("/api/follow/blog/" + savedBlogId + "/followers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        System.out.println("✅ Got followers of blog");
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/follow/user/{id}/blog/{id}/status → isFollowing = true")
    void testIsFollowingTrue() throws Exception {
        mockMvc.perform(get("/api/follow/user/" + savedUserId
                        + "/blog/" + savedBlogId + "/status"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        System.out.println("✅ isFollowing returned true");
    }

    @Test
    @Order(7)
    @DisplayName("7. PATCH /api/follow/user/{id}/blog/{id}/unfollow → Unfollow → status=INACTIVE")
    void testUnfollowBlog() throws Exception {
        mockMvc.perform(patch("/api/follow/user/" + savedUserId
                        + "/blog/" + savedBlogId + "/unfollow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        System.out.println("✅ Unfollowed blog — status = INACTIVE");
    }

    @Test
    @Order(8)
    @DisplayName("8. DELETE /api/follow/{followId} → Delete follow record → 204 No Content")
    void testDeleteFollow() throws Exception {
        mockMvc.perform(delete("/api/follow/" + savedFollowId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted follow record");
    }

    @Test
    @Order(9)
    @DisplayName("9. GET /api/follow/{followId} → Deleted → 404 Not Found")
    void testGetDeletedFollow() throws Exception {
        mockMvc.perform(get("/api/follow/" + savedFollowId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted follow returns 404");
    }

    @Test
    @Order(10)
    @DisplayName("10. Final DB state verification")
    void testFinalDatabaseState() {
        Assertions.assertFalse(followingBlogRepository.existsById(savedFollowId));
        System.out.println("✅ Final DB state verified");
    }
}
