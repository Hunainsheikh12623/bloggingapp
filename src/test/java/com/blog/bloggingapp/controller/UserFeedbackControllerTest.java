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
public class UserFeedbackControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserFeedbackRepository userFeedbackRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ObjectMapper objectMapper;

    private static Integer savedFeedbackId;
    private static Integer guestFeedbackId;
    private static Integer deleteFeedbackId;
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
    @DisplayName("1. POST /api/feedbacks → Submit feedback as logged-in user → 201 Created")
    void testSubmitFeedbackAsLoggedInUser() throws Exception {
        String body = """
                {
                    "user": { "userId": %d },
                    "userName": "Hunain Shaikh",
                    "userEmail": "hunain@gmail.com",
                    "feedback": "Great blogging platform! Really enjoying using it."
                }
                """.formatted(savedUserId);

        String response = mockMvc.perform(post("/api/feedbacks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.feedbackId").exists())
                .andExpect(jsonPath("$.userName").value("Hunain Shaikh"))
                .andExpect(jsonPath("$.userEmail").value("hunain@gmail.com"))
                .andExpect(jsonPath("$.feedback")
                        .value("Great blogging platform! Really enjoying using it."))
                .andReturn().getResponse().getContentAsString();

        savedFeedbackId = objectMapper.readTree(response).get("feedbackId").asInt();
        System.out.println("✅ Submitted feedback as logged-in user, id: " + savedFeedbackId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/feedbacks → Submit as guest (no userId) → 201 Created")
    void testSubmitFeedbackAsGuest() throws Exception {
        String body = """
                {
                    "userName": "Guest User",
                    "userEmail": "guest@gmail.com",
                    "feedback": "Feedback submitted without login."
                }
                """;

        String response = mockMvc.perform(post("/api/feedbacks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.feedbackId").exists())
                .andExpect(jsonPath("$.userName").value("Guest User"))
                .andExpect(jsonPath("$.userEmail").value("guest@gmail.com"))
                .andReturn().getResponse().getContentAsString();

        guestFeedbackId = objectMapper.readTree(response).get("feedbackId").asInt();
        System.out.println("✅ Submitted guest feedback, id: " + guestFeedbackId);
    }

    @Test
    @Order(3)
    @DisplayName("3. POST /api/feedbacks → Create spare for delete → 201 Created")
    void testSubmitSpareFeedback() throws Exception {
        String body = """
                {
                    "userName": "Spare User",
                    "userEmail": "spare@gmail.com",
                    "feedback": "This feedback will be deleted."
                }
                """;

        String response = mockMvc.perform(post("/api/feedbacks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        deleteFeedbackId = objectMapper.readTree(response).get("feedbackId").asInt();
        System.out.println("✅ Created spare feedback with id: " + deleteFeedbackId);
    }

    @Test
    @Order(4)
    @DisplayName("4. GET /api/feedbacks → Get all feedbacks → 200 OK")
    void testGetAllFeedbacks() throws Exception {
        mockMvc.perform(get("/api/feedbacks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$[*].userEmail",
                        hasItems("hunain@gmail.com", "guest@gmail.com")));

        System.out.println("✅ Got all feedbacks");
    }

    @Test
    @Order(5)
    @DisplayName("5. GET /api/feedbacks/{feedbackId} → Get by id → 200 OK")
    void testGetFeedbackById() throws Exception {
        mockMvc.perform(get("/api/feedbacks/" + savedFeedbackId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedbackId").value(savedFeedbackId))
                .andExpect(jsonPath("$.userName").value("Hunain Shaikh"));

        System.out.println("✅ Got feedback by id: " + savedFeedbackId);
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/feedbacks/{feedbackId} → Non-existent → 404 Not Found")
    void testGetFeedbackByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/feedbacks/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Feedback not found with id: 99999"));

        System.out.println("✅ Correctly returned 404");
    }

    @Test
    @Order(7)
    @DisplayName("7. GET /api/feedbacks/user/{userId} → Feedbacks by user → 200 OK")
    void testGetFeedbacksByUser() throws Exception {
        mockMvc.perform(get("/api/feedbacks/user/" + savedUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[*].userEmail", hasItem("hunain@gmail.com")));

        System.out.println("✅ Got feedbacks by user id: " + savedUserId);
    }

    @Test
    @Order(8)
    @DisplayName("8. GET /api/feedbacks/email/{email} → Feedbacks by email → 200 OK")
    void testGetFeedbacksByEmail() throws Exception {
        mockMvc.perform(get("/api/feedbacks/email/guest@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].userEmail", everyItem(is("guest@gmail.com"))));

        System.out.println("✅ Got feedbacks by email");
    }

    @Test
    @Order(9)
    @DisplayName("9. DELETE /api/feedbacks/{feedbackId} → Delete spare → 204 No Content")
    void testDeleteFeedback() throws Exception {
        mockMvc.perform(delete("/api/feedbacks/" + deleteFeedbackId))
                .andExpect(status().isNoContent());

        System.out.println("✅ Deleted spare feedback");
    }

    @Test
    @Order(10)
    @DisplayName("10. GET /api/feedbacks/{feedbackId} → Deleted → 404 Not Found")
    void testGetDeletedFeedback() throws Exception {
        mockMvc.perform(get("/api/feedbacks/" + deleteFeedbackId))
                .andExpect(status().isNotFound());

        System.out.println("✅ Confirmed deleted feedback returns 404");
    }

    @Test
    @Order(11)
    @DisplayName("11. DELETE /api/feedbacks/{feedbackId} → Non-existent → 404 Not Found")
    void testDeleteFeedbackNotFound() throws Exception {
        mockMvc.perform(delete("/api/feedbacks/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Feedback not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for delete on non-existent feedback");
    }

    @Test
    @Order(12)
    @DisplayName("12. Final DB state verification")
    void testFinalDatabaseState() {
        Assertions.assertTrue(userFeedbackRepository.existsById(savedFeedbackId));
        Assertions.assertTrue(userFeedbackRepository.existsById(guestFeedbackId));
        Assertions.assertFalse(userFeedbackRepository.existsById(deleteFeedbackId));
        System.out.println("✅ Final DB state verified — logged-in and guest feedbacks exist, spare deleted");
    }
}
