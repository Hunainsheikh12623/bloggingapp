package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.Role;
import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.repository.BlogRepository;
import com.blog.bloggingapp.repository.RoleRepository;
import com.blog.bloggingapp.repository.SettingRepository;
import com.blog.bloggingapp.repository.UserFeedbackRepository;
import com.blog.bloggingapp.repository.UserRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SuppressWarnings("unused")
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private Integer savedUserId;
    private Integer deleteUserId;
    private static Integer savedRoleId;

    // ─────────────────────────────────────────────
    // SETUP — ensure role exists
    // ─────────────────────────────────────────────

    @Autowired
    private BlogRepository blogRepository;

    @Autowired  
    private SettingRepository settingRepository;

    @Autowired
    private UserFeedbackRepository userFeedbackRepository;

    @BeforeAll
        static void setup(@Autowired UserRepository userRepository,
                        @Autowired RoleRepository roleRepository,
                        @Autowired BlogRepository blogRepository,
                        @Autowired SettingRepository settingRepository,
                        @Autowired UserFeedbackRepository userFeedbackRepository) {

        // Clean in correct order — children first, then parent
        userRepository.findByEmail("hunain@gmail.com").ifPresent(u -> {
                userFeedbackRepository.findByUserUserId(u.getUserId())
                        .forEach(userFeedbackRepository::delete);
                settingRepository.findByUserUserId(u.getUserId())
                        .forEach(settingRepository::delete);
                blogRepository.findByUserUserId(u.getUserId())
                        .forEach(blogRepository::delete);
                userRepository.delete(u);
        });

        userRepository.findByEmail("testuser@gmail.com").ifPresent(u -> {
                userFeedbackRepository.findByUserUserId(u.getUserId())
                        .forEach(userFeedbackRepository::delete);
                settingRepository.findByUserUserId(u.getUserId())
                        .forEach(settingRepository::delete);
                blogRepository.findByUserUserId(u.getUserId())
                        .forEach(blogRepository::delete);
                userRepository.delete(u);
        });

        // Set roleId once
        Role role = roleRepository.findByRoleType("ADMIN")
                .orElseGet(() -> roleRepository.save(
                        Role.builder().roleType("ADMIN").isActive(true).build()));
        savedRoleId = role.getRoleId();
        }
    // ─────────────────────────────────────────────
    // 1. CREATE USER
    // ─────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("1. POST /api/users → Create admin user → 201 Created")
    void testCreateAdminUser() throws Exception {
        String body = """
                {
                    "role": { "roleId": %d },
                    "firstName": "Hunain",
                    "lastName": "Shaikh",
                    "email": "hunain@gmail.com",
                    "password": "password123",
                    "gender": "Male",
                    "dateOfBirth": "2000-01-15",
                    "address": "Karachi, Pakistan",
                    "isApproved": false,
                    "isActive": true
                }
                """.formatted(savedRoleId);

        String response = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.firstName").value("Hunain"))
                .andExpect(jsonPath("$.lastName").value("Shaikh"))
                .andExpect(jsonPath("$.email").value("hunain@gmail.com"))
                .andExpect(jsonPath("$.isApproved").value(false))
                .andExpect(jsonPath("$.isActive").value(true))
                .andReturn().getResponse().getContentAsString();

        savedUserId = objectMapper.readTree(response).get("userId").asInt();
        System.out.println("✅ Created admin user with id: " + savedUserId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/users → Create spare user for delete test → 201 Created")
    void testCreateSpareUser() throws Exception {
        String body = """
                {
                    "role": { "roleId": %d },
                    "firstName": "Test",
                    "lastName": "User",
                    "email": "testuser@gmail.com",
                    "password": "test123",
                    "gender": "Male",
                    "isApproved": false,
                    "isActive": true
                }
                """.formatted(savedRoleId);

        String response = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").exists())
                .andReturn().getResponse().getContentAsString();

        deleteUserId = objectMapper.readTree(response).get("userId").asInt();
        System.out.println("✅ Created spare user with id: " + deleteUserId);
    }

    @Test
    @Order(3)
    @DisplayName("3. POST /api/users → Duplicate email → 400 Bad Request")
    void testCreateUserDuplicateEmail() throws Exception {
        String body = """
                {
                    "role": { "roleId": %d },
                    "firstName": "Duplicate",
                    "lastName": "User",
                    "email": "hunain@gmail.com",
                    "password": "pass123",
                    "isApproved": false,
                    "isActive": true
                }
                """.formatted(savedRoleId);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Email already in use: hunain@gmail.com"));

        System.out.println("✅ Duplicate email correctly rejected with 400");
    }

    // ─────────────────────────────────────────────
    // 2. GET ALL USERS
    // ─────────────────────────────────────────────

    @Test
    @Order(4)
    @DisplayName("4. GET /api/users → Get all users → 200 OK")
    void testGetAllUsers() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[*].email", hasItem("hunain@gmail.com")));

        System.out.println("✅ Got all users");
    }

    // ─────────────────────────────────────────────
    // 3. GET USER BY ID
    // ─────────────────────────────────────────────

    @Test
    @Order(5)
    @DisplayName("5. GET /api/users/{userId} → Get user by id → 200 OK")
    void testGetUserById() throws Exception {
        mockMvc.perform(get("/api/users/" + savedUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(savedUserId))
                .andExpect(jsonPath("$.firstName").value("Hunain"))
                .andExpect(jsonPath("$.email").value("hunain@gmail.com"));

        System.out.println("✅ Got user by id: " + savedUserId);
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/users/{userId} → Non-existent id → 404 Not Found")
    void testGetUserByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/users/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("User not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for non-existent user");
    }

    // ─────────────────────────────────────────────
    // 4. GET USER BY EMAIL
    // ─────────────────────────────────────────────

    @Test
    @Order(7)
    @DisplayName("7. GET /api/users/email/{email} → Get by email → 200 OK")
    void testGetUserByEmail() throws Exception {
        mockMvc.perform(get("/api/users/email/hunain@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("hunain@gmail.com"))
                .andExpect(jsonPath("$.firstName").value("Hunain"));

        System.out.println("✅ Got user by email");
    }

    @Test
    @Order(8)
    @DisplayName("8. GET /api/users/email/{email} → Non-existent email → 404 Not Found")
    void testGetUserByEmailNotFound() throws Exception {
        mockMvc.perform(get("/api/users/email/ghost@gmail.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("User not found with email: ghost@gmail.com"));

        System.out.println("✅ Correctly returned 404 for non-existent email");
    }

    // ─────────────────────────────────────────────
    // 5. GET ACTIVE / PENDING
    // ─────────────────────────────────────────────

    @Test
    @Order(9)
    @DisplayName("9. GET /api/users/active → Returns only active users → 200 OK")
    void testGetActiveUsers() throws Exception {
        mockMvc.perform(get("/api/users/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].isActive", everyItem(is(true))));

        System.out.println("✅ Got active users — all isActive = true");
    }

    @Test
    @Order(10)
    @DisplayName("10. GET /api/users/pending-approval → Returns unapproved users → 200 OK")
    void testGetPendingApprovalUsers() throws Exception {
        mockMvc.perform(get("/api/users/pending-approval"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].isApproved", everyItem(is(false))));

        System.out.println("✅ Got pending approval users — all isApproved = false");
    }

    @Test
    @Order(11)
    @DisplayName("11. GET /api/users/role/{roleId} → Get users by role → 200 OK")
    void testGetUsersByRole() throws Exception {
        mockMvc.perform(get("/api/users/role/" + savedRoleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        System.out.println("✅ Got users by role id: " + savedRoleId);
    }

    // ─────────────────────────────────────────────
    // 6. UPDATE USER
    // ─────────────────────────────────────────────

    @Test
    @Order(12)
    @DisplayName("12. PUT /api/users/{userId} → Update user info → 200 OK")
    void testUpdateUser() throws Exception {
        String body = """
                {
                    "firstName": "Hunain Updated",
                    "lastName": "Shaikh Updated",
                    "gender": "Male",
                    "address": "Lahore, Pakistan",
                    "dateOfBirth": "2000-01-15"
                }
                """;

        mockMvc.perform(put("/api/users/" + savedUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(savedUserId))
                .andExpect(jsonPath("$.firstName").value("Hunain Updated"))
                .andExpect(jsonPath("$.address").value("Lahore, Pakistan"));

        System.out.println("✅ User updated successfully");
    }

    @Test
    @Order(13)
    @DisplayName("13. PUT /api/users/{userId} → Non-existent id → 404 Not Found")
    void testUpdateUserNotFound() throws Exception {
        String body = """
                {
                    "firstName": "Ghost",
                    "lastName": "User"
                }
                """;

        mockMvc.perform(put("/api/users/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("User not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for update on non-existent user");
    }

    // ─────────────────────────────────────────────
    // 7. APPROVE USER
    // ─────────────────────────────────────────────

    @Test
    @Order(14)
    @DisplayName("14. PATCH /api/users/{userId}/approve → Approve user → isApproved = true")
    void testApproveUser() throws Exception {
        mockMvc.perform(patch("/api/users/" + savedUserId + "/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(savedUserId))
                .andExpect(jsonPath("$.isApproved").value(true));

        System.out.println("✅ User approved — isApproved = true");
    }

    @Test
    @Order(15)
    @DisplayName("15. GET /api/users/pending-approval → Approved user no longer in pending list")
    void testApprovedUserNotInPending() throws Exception {
        mockMvc.perform(get("/api/users/pending-approval"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].userId", not(hasItem(savedUserId))));

        System.out.println("✅ Approved user removed from pending list");
    }

    // ─────────────────────────────────────────────
    // 8. TOGGLE STATUS
    // ─────────────────────────────────────────────

    @Test
    @Order(16)
    @DisplayName("16. PATCH /api/users/{userId}/toggle-status → Deactivate → isActive = false")
    void testToggleUserStatusDeactivate() throws Exception {
        mockMvc.perform(patch("/api/users/" + savedUserId + "/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));

        System.out.println("✅ User deactivated — isActive = false");
    }

    @Test
    @Order(17)
    @DisplayName("17. GET /api/users/active → Deactivated user not in active list")
    void testDeactivatedUserNotInActiveList() throws Exception {
        mockMvc.perform(get("/api/users/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].userId", not(hasItem(savedUserId))));

        System.out.println("✅ Deactivated user excluded from active list");
    }

    @Test
    @Order(18)
    @DisplayName("18. PATCH /api/users/{userId}/toggle-status → Reactivate → isActive = true")
    void testToggleUserStatusReactivate() throws Exception {
        mockMvc.perform(patch("/api/users/" + savedUserId + "/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(true));

        System.out.println("✅ User reactivated — isActive = true");
    }

    // ─────────────────────────────────────────────
    // 9. DELETE USER
    // ─────────────────────────────────────────────

    @Test
    @Order(19)
    @DisplayName("19. DELETE /api/users/{userId} → Delete spare user → 204 No Content")
    void testDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/users/" + deleteUserId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare user with id: " + deleteUserId);
    }

    @Test
    @Order(20)
    @DisplayName("20. GET /api/users/{userId} → Deleted user → 404 Not Found")
    void testGetDeletedUser() throws Exception {
        mockMvc.perform(get("/api/users/" + deleteUserId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("User not found with id: " + deleteUserId));

        System.out.println("✅ Confirmed deleted user returns 404");
    }

    @Test
    @Order(21)
    @DisplayName("21. DELETE /api/users/{userId} → Non-existent id → 404 Not Found")
    void testDeleteUserNotFound() throws Exception {
        mockMvc.perform(delete("/api/users/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("User not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for delete on non-existent user");
    }

    // ─────────────────────────────────────────────
    // 10. VERIFY FINAL DB STATE
    // ─────────────────────────────────────────────

    @Test
    @Order(22)
    @DisplayName("22. Final DB state → Hunain exists, testuser deleted")
    void testFinalDatabaseState() throws Exception {
        Assertions.assertTrue(userRepository.findByEmail("hunain@gmail.com").isPresent());
        Assertions.assertFalse(userRepository.findByEmail("testuser@gmail.com").isPresent());

        System.out.println("✅ Final DB state verified");
    }
}
