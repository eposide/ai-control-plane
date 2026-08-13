package com.aicontrolplane;

import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.UserRole;
import com.aicontrolplane.repository.AuditEventRepository;
import com.aicontrolplane.repository.PromptRepository;
import com.aicontrolplane.repository.PromptVersionRepository;
import com.aicontrolplane.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuditIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PromptRepository promptRepository;

    @Autowired
    private PromptVersionRepository promptVersionRepository;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        auditEventRepository.deleteAll();
        promptVersionRepository.deleteAll();
        promptRepository.deleteAll();
        userRepository.deleteAll();

        User engineer = User.builder()
                .username("engineer")
                .email("engineer@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(UserRole.PROMPT_ENGINEER)
                .build();
        userRepository.save(engineer);

        User admin = User.builder()
                .username("admin")
                .email("admin@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(UserRole.ADMIN)
                .build();
        userRepository.save(admin);
    }

    private String obtainToken(String username) throws Exception {
        Map<String, String> body = Map.of("username", username, "password", "password123");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        Map<?, ?> response = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        return response.get("token").toString();
    }

    @Test
    void auditEndpoint_adminCanQueryByEntityType() throws Exception {
        // Create a prompt as engineer — this writes an audit event
        String engineerToken = obtainToken("engineer");
        mockMvc.perform(post("/api/v1/prompts")
                        .header("Authorization", "Bearer " + engineerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Audit Test Prompt",
                                "key", "audit-test-prompt"))))
                .andExpect(status().isCreated());

        // Admin queries the audit log
        String adminToken = obtainToken("admin");
        mockMvc.perform(get("/api/v1/audit")
                        .param("entityType", "PROMPT")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0]").exists());
    }

    @Test
    void auditEndpoint_nonAdminForbidden() throws Exception {
        String engineerToken = obtainToken("engineer");
        mockMvc.perform(get("/api/v1/audit")
                        .header("Authorization", "Bearer " + engineerToken))
                .andExpect(status().isForbidden());
    }
}
