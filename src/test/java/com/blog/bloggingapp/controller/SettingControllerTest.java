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
public class SettingControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private SettingRepository settingRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private static Integer savedSettingId;
    private static Integer deleteSettingId;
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
    @DisplayName("1. POST /api/settings → Create setting → 201 Created")
    void testCreateSetting() throws Exception {
        String body = """
                {
                    "user": { "userId": %d },
                    "settingKey": "theme",
                    "settingValue": "dark",
                    "settingStatus": "ACTIVE"
                }
                """.formatted(savedUserId);

        String response = mockMvc.perform(post("/api/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.settingId").exists())
                .andExpect(jsonPath("$.settingKey").value("theme"))
                .andExpect(jsonPath("$.settingValue").value("dark"))
                .andExpect(jsonPath("$.settingStatus").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();

        savedSettingId = objectMapper.readTree(response).get("settingId").asInt();
        System.out.println("✅ Created setting with id: " + savedSettingId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/settings → Create spare for delete → 201 Created")
    void testCreateSpareSetting() throws Exception {
        String body = """
                {
                    "user": { "userId": %d },
                    "settingKey": "language",
                    "settingValue": "en",
                    "settingStatus": "ACTIVE"
                }
                """.formatted(savedUserId);

        String response = mockMvc.perform(post("/api/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        deleteSettingId = objectMapper.readTree(response).get("settingId").asInt();
        System.out.println("✅ Created spare setting with id: " + deleteSettingId);
    }

    @Test
    @Order(3)
    @DisplayName("3. GET /api/settings/{settingId} → Get by id → 200 OK")
    void testGetSettingById() throws Exception {
        mockMvc.perform(get("/api/settings/" + savedSettingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settingId").value(savedSettingId))
                .andExpect(jsonPath("$.settingKey").value("theme"))
                .andExpect(jsonPath("$.settingValue").value("dark"));

        System.out.println("✅ Got setting by id: " + savedSettingId);
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/settings/{settingId} → Non-existent → 404 Not Found")
    void testGetSettingByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/settings/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Setting not found with id: 99999"));

        System.out.println("✅ Correctly returned 404");
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/settings/user/{userId} → Settings by user → 200 OK")
    void testGetSettingsByUser() throws Exception {
        mockMvc.perform(get("/api/settings/user/" + savedUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        System.out.println("✅ Got settings by user");
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/settings/user/{userId}/key/theme → By user & key → 200 OK")
    void testGetSettingByUserAndKey() throws Exception {
        mockMvc.perform(get("/api/settings/user/" + savedUserId + "/key/theme"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settingKey").value("theme"))
                .andExpect(jsonPath("$.settingValue").value("dark"));

        System.out.println("✅ Got setting by user and key");
    }

    @Test
    @Order(7)
    @DisplayName("7. GET /api/settings/status/ACTIVE → By status → 200 OK")
    void testGetSettingsByStatus() throws Exception {
        mockMvc.perform(get("/api/settings/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].settingStatus", everyItem(is("ACTIVE"))));

        System.out.println("✅ Got settings by status ACTIVE");
    }

    @Test
    @Order(8)
    @DisplayName("8. PUT /api/settings/{settingId} → Update value → 200 OK")
    void testUpdateSetting() throws Exception {
        String body = """
                {
                    "settingKey": "theme",
                    "settingValue": "light",
                    "settingStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/settings/" + savedSettingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settingKey").value("theme"))
                .andExpect(jsonPath("$.settingValue").value("light"));

        System.out.println("✅ Setting updated — theme changed from dark to light");
    }

    @Test
    @Order(9)
    @DisplayName("9. PUT /api/settings/{settingId} → Non-existent → 404 Not Found")
    void testUpdateSettingNotFound() throws Exception {
        String body = """
                {
                    "settingKey": "ghost",
                    "settingValue": "value",
                    "settingStatus": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/settings/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Setting not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for update");
    }

    @Test
    @Order(10)
    @DisplayName("10. DELETE /api/settings/{settingId} → Delete spare → 204 No Content")
    void testDeleteSetting() throws Exception {
        mockMvc.perform(delete("/api/settings/" + deleteSettingId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare setting");
    }

    @Test
    @Order(11)
    @DisplayName("11. GET /api/settings/{settingId} → Deleted → 404 Not Found")
    void testGetDeletedSetting() throws Exception {
        mockMvc.perform(get("/api/settings/" + deleteSettingId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted setting returns 404");
    }

    @Test
    @Order(12)
    @DisplayName("12. Final DB state verification")
    void testFinalDatabaseState() {
        Assertions.assertTrue(settingRepository.existsById(savedSettingId));
        Assertions.assertFalse(settingRepository.existsById(deleteSettingId));
        System.out.println("✅ Final DB state verified");
    }
}
