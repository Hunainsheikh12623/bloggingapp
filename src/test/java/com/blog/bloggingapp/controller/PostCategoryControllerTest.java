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


@SuppressWarnings("unused")
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PostCategoryControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PostCategoryRepository postCategoryRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private BlogRepository blogRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private static Integer savedPostId;
    private static Integer savedCategoryId;
    private static Integer savedPostCategoryId;

    @BeforeEach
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
                            .blog(blog).postTitle("Test Post").postSummary("summary")
                            .postDescription("desc").postStatus("PUBLISHED")
                            .isCommentAllowed(true).build()));
            savedPostId = post.getPostId();

            Category category = categoryRepository
                    .findByCategoryTitleContainingIgnoreCase("Technology")
                    .stream().findFirst()
                    .orElseGet(() -> categoryRepository.save(Category.builder()
                            .categoryTitle("Technology")
                            .categoryDescription("Tech category")
                            .categoryStatus("ACTIVE").build()));
            savedCategoryId = category.getCategoryId();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. POST /api/post-categories/post/{postId}/category/{categoryId} → Assign → 201")
    void testAssignCategoryToPost() throws Exception {
        String response = mockMvc.perform(
                        post("/api/post-categories/post/" + savedPostId
                                + "/category/" + savedCategoryId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.postCategoryId").exists())
                .andReturn().getResponse().getContentAsString();

        savedPostCategoryId = objectMapper.readTree(response).get("postCategoryId").asInt();
        System.out.println("✅ Assigned category to post, postCategoryId: " + savedPostCategoryId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST same assignment again → Duplicate → 400 Bad Request")
    void testAssignDuplicateCategoryToPost() throws Exception {
        mockMvc.perform(
                        post("/api/post-categories/post/" + savedPostId
                                + "/category/" + savedCategoryId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Category already assigned to this post."));

        System.out.println("✅ Duplicate assignment correctly rejected");
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/post-categories/post/{postId} → Categories of post → 200 OK")
    void testGetCategoriesByPost() throws Exception {
        mockMvc.perform(get("/api/post-categories/post/" + savedPostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        System.out.println("✅ Got categories of post");
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/post-categories/category/{categoryId} → Posts in category → 200 OK")
    void testGetPostsByCategory() throws Exception {
        mockMvc.perform(get("/api/post-categories/category/" + savedCategoryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        System.out.println("✅ Got posts in category");
    }

    @Test
    @Order(5)
    @DisplayName("5. DELETE /api/post-categories/{postCategoryId} → Delete by id → 204")
    void testDeletePostCategory() throws Exception {
        mockMvc.perform(delete("/api/post-categories/" + savedPostCategoryId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted post-category record");
    }

    @Test
    @Order(6)
    @DisplayName("6. POST reassign after delete → 201 Created again")
    void testReassignAfterDelete() throws Exception {
        String response = mockMvc.perform(
                        post("/api/post-categories/post/" + savedPostId
                                + "/category/" + savedCategoryId))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        savedPostCategoryId = objectMapper.readTree(response).get("postCategoryId").asInt();
        System.out.println("✅ Reassigned category after delete, new id: " + savedPostCategoryId);
    }

    @Test
    @Order(7)
    @DisplayName("7. DELETE /post/{postId}/category/{categoryId} → Remove by postId+categoryId → 204")
    void testRemoveCategoryFromPost() throws Exception {
        mockMvc.perform(delete("/api/post-categories/post/" + savedPostId
                        + "/category/" + savedCategoryId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Removed category from post using postId + categoryId");
    }

    @Test
    @Order(8)
    @DisplayName("8. GET /api/post-categories/post/{postId} → After removal → empty list")
    void testCategoriesEmptyAfterRemoval() throws Exception {
        mockMvc.perform(get("/api/post-categories/post/" + savedPostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));

        System.out.println("✅ Post has no categories after removal");
    }
}
