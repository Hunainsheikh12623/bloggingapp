package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.Role;
import com.blog.bloggingapp.repository.RoleRepository;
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
public class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Shared roleId used across tests
    private static Integer savedRoleId;
    private static Integer deleteRoleId;

    // ─────────────────────────────────────────────
    // 1. CREATE ROLE — POST /api/roles
    // ─────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("1. POST /api/roles → Create ADMIN role → 201 Created")
    void testCreateAdminRole() throws Exception {
        Role role = Role.builder()
                .roleType("ADMIN")
                .isActive(true)
                .build();

        String response = mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(role)))
                .andExpect(status().isCreated())                          // 201
                .andExpect(jsonPath("$.roleId").exists())                 // id generated
                .andExpect(jsonPath("$.roleType").value("ADMIN"))         // correct type
                .andExpect(jsonPath("$.isActive").value(true))            // active by default
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Save roleId for next tests
        savedRoleId = objectMapper.readTree(response).get("roleId").asInt();
        System.out.println("✅ Created ADMIN role with id: " + savedRoleId);
    }

    @Test
    @Order(2)
    @DisplayName("2. POST /api/roles → Create USER role → 201 Created")
    void testCreateUserRole() throws Exception {
        Role role = Role.builder()
                .roleType("USER")
                .isActive(true)
                .build();

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(role)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roleId").exists())
                .andExpect(jsonPath("$.roleType").value("USER"))
                .andExpect(jsonPath("$.isActive").value(true));

        System.out.println("✅ Created USER role");
    }

    @Test
    @Order(3)
    @DisplayName("3. POST /api/roles → Create spare role for delete test → 201 Created")
    void testCreateSpareRole() throws Exception {
        Role role = Role.builder()
                .roleType("MODERATOR")
                .isActive(true)
                .build();

        String response = mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(role)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roleType").value("MODERATOR"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        deleteRoleId = objectMapper.readTree(response).get("roleId").asInt();
        System.out.println("✅ Created MODERATOR role with id: " + deleteRoleId);
    }

    // ─────────────────────────────────────────────
    // 2. GET ALL ROLES — GET /api/roles
    // ─────────────────────────────────────────────

    @Test
    @Order(4)
    @DisplayName("4. GET /api/roles → Get all roles → 200 OK")
    void testGetAllRoles() throws Exception {
        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())                               // 200
                .andExpect(jsonPath("$").isArray())                       // returns array
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3)))) // at least 3
                .andExpect(jsonPath("$[*].roleType",
                        hasItems("ADMIN", "USER", "MODERATOR")));         // all roles present

        System.out.println("✅ Got all roles");
    }

    // ─────────────────────────────────────────────
    // 3. GET ROLE BY ID — GET /api/roles/{roleId}
    // ─────────────────────────────────────────────

    @Test
    @Order(5)
    @DisplayName("5. GET /api/roles/{roleId} → Get ADMIN role by id → 200 OK")
    void testGetRoleById() throws Exception {
        mockMvc.perform(get("/api/roles/" + savedRoleId))
                .andExpect(status().isOk())                               // 200
                .andExpect(jsonPath("$.roleId").value(savedRoleId))       // correct id
                .andExpect(jsonPath("$.roleType").value("ADMIN"))         // correct type
                .andExpect(jsonPath("$.isActive").value(true));           // active

        System.out.println("✅ Got role by id: " + savedRoleId);
    }

    @Test
    @Order(6)
    @DisplayName("6. GET /api/roles/{roleId} → Non-existent id → 404 Not Found")
    void testGetRoleByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/roles/99999"))
                .andExpect(status().isNotFound())                         // 404
                .andExpect(jsonPath("$.message")
                        .value("Role not found with id: 99999"));         // error message

        System.out.println("✅ Correctly returned 404 for non-existent role");
    }

    // ─────────────────────────────────────────────
    // 4. GET ACTIVE ROLES — GET /api/roles/active
    // ─────────────────────────────────────────────

    @Test
    @Order(7)
    @DisplayName("7. GET /api/roles/active → All roles active → returns all → 200 OK")
    void testGetActiveRoles() throws Exception {
        mockMvc.perform(get("/api/roles/active"))
                .andExpect(status().isOk())                               // 200
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[*].isActive", everyItem(is(true)))); // all must be active

        System.out.println("✅ Got active roles — all isActive = true");
    }

    // ─────────────────────────────────────────────
    // 5. TOGGLE STATUS — PATCH /api/roles/{id}/toggle-status
    // ─────────────────────────────────────────────

    @Test
    @Order(8)
    @DisplayName("8. PATCH /api/roles/{roleId}/toggle-status → Deactivate → isActive becomes false")
    void testToggleRoleStatusDeactivate() throws Exception {
        mockMvc.perform(patch("/api/roles/" + savedRoleId + "/toggle-status"))
                .andExpect(status().isOk())                               // 200
                .andExpect(jsonPath("$.roleId").value(savedRoleId))
                .andExpect(jsonPath("$.isActive").value(false));          // flipped to false

        System.out.println("✅ Role deactivated — isActive = false");
    }

    @Test
    @Order(9)
    @DisplayName("9. GET /api/roles/active → After deactivation → deactivated role not in list")
    void testActiveRolesAfterDeactivation() throws Exception {
        mockMvc.perform(get("/api/roles/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].isActive", everyItem(is(true)))) // all returned are active
                .andExpect(jsonPath("$[*].roleId",
                        not(hasItem(savedRoleId))));                       // deactivated not included

        System.out.println("✅ Deactivated role correctly excluded from active list");
    }

    @Test
    @Order(10)
    @DisplayName("10. PATCH /api/roles/{roleId}/toggle-status → Reactivate → isActive becomes true")
    void testToggleRoleStatusReactivate() throws Exception {
        mockMvc.perform(patch("/api/roles/" + savedRoleId + "/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleId").value(savedRoleId))
                .andExpect(jsonPath("$.isActive").value(true));           // flipped back to true

        System.out.println("✅ Role reactivated — isActive = true");
    }

    // ─────────────────────────────────────────────
    // 6. UPDATE ROLE — PUT /api/roles/{roleId}
    // ─────────────────────────────────────────────

    @Test
    @Order(11)
    @DisplayName("11. PUT /api/roles/{roleId} → Update roleType → 200 OK")
    void testUpdateRole() throws Exception {
        Role updatedRole = Role.builder()
                .roleType("SUPER_ADMIN")
                .isActive(true)
                .build();

        mockMvc.perform(put("/api/roles/" + savedRoleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRole)))
                .andExpect(status().isOk())                               // 200
                .andExpect(jsonPath("$.roleId").value(savedRoleId))       // same id
                .andExpect(jsonPath("$.roleType").value("SUPER_ADMIN"))   // updated type
                .andExpect(jsonPath("$.isActive").value(true));           // still active

        System.out.println("✅ Role updated to SUPER_ADMIN");
    }

    @Test
    @Order(12)
    @DisplayName("12. PUT /api/roles/{roleId} → Non-existent id → 404 Not Found")
    void testUpdateRoleNotFound() throws Exception {
        Role updatedRole = Role.builder()
                .roleType("GHOST")
                .isActive(true)
                .build();

        mockMvc.perform(put("/api/roles/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRole)))
                .andExpect(status().isNotFound())                         // 404
                .andExpect(jsonPath("$.message")
                        .value("Role not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for update on non-existent role");
    }

    // ─────────────────────────────────────────────
    // 7. DELETE ROLE — DELETE /api/roles/{roleId}
    // ─────────────────────────────────────────────

    @Test
    @Order(13)
    @DisplayName("13. DELETE /api/roles/{roleId} → Delete MODERATOR role → 204 No Content")
    void testDeleteRole() throws Exception {
        mockMvc.perform(delete("/api/roles/" + deleteRoleId))
                .andExpect(status().isNoContent());                       // 204

        System.out.println("✅ Deleted MODERATOR role with id: " + deleteRoleId);
    }

    @Test
    @Order(14)
    @DisplayName("14. GET /api/roles/{roleId} → After delete → 404 Not Found")
    void testGetDeletedRole() throws Exception {
        mockMvc.perform(get("/api/roles/" + deleteRoleId))
                .andExpect(status().isNotFound())                         // 404
                .andExpect(jsonPath("$.message")
                        .value("Role not found with id: " + deleteRoleId));

        System.out.println("✅ Confirmed deleted role returns 404");
    }

    @Test
    @Order(15)
    @DisplayName("15. DELETE /api/roles/{roleId} → Non-existent id → 404 Not Found")
    void testDeleteRoleNotFound() throws Exception {
        mockMvc.perform(delete("/api/roles/99999"))
                .andExpect(status().isNotFound())                         // 404
                .andExpect(jsonPath("$.message")
                        .value("Role not found with id: 99999"));

        System.out.println("✅ Correctly returned 404 for delete on non-existent role");
    }

    // ─────────────────────────────────────────────
    // 8. VERIFY FINAL STATE IN DATABASE
    // ─────────────────────────────────────────────

    @Test
    @Order(16)
    @DisplayName("16. GET /api/roles → Final state → ADMIN and USER remain")
    void testFinalDatabaseState() throws Exception {
        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].roleType", hasItems("SUPER_ADMIN", "USER")))  // these remain
                .andExpect(jsonPath("$[*].roleType", not(hasItem("MODERATOR"))));       // this was deleted

        // Also verify directly in DB via repository
        Assertions.assertTrue(roleRepository.findByRoleType("SUPER_ADMIN").isPresent());
        Assertions.assertTrue(roleRepository.findByRoleType("USER").isPresent());
        Assertions.assertFalse(roleRepository.findByRoleType("MODERATOR").isPresent());

        System.out.println("✅ Final DB state verified — MODERATOR deleted, SUPER_ADMIN and USER remain");
    }
}
