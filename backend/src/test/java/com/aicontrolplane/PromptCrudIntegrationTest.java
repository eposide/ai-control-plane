package com.aicontrolplane;

import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.UserRole;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PromptCrudIntegrationTest {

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
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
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
    }

    private String obtainToken() throws Exception {
        Map<String, String> body = Map.of("username", "engineer", "password", "password123");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        Map<?, ?> response = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        return response.get("token").toString();
    }

    @Test
    void promptCrud_createGetAndAddVersion() throws Exception {
        String token = obtainToken();

        // 1. Create a prompt
        Map<String, String> createBody = Map.of(
                "name", "My Greeting Prompt",
                "key", "my-greeting-prompt"
        );
        MvcResult createResult = mockMvc.perform(post("/api/v1/prompts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.key").value("my-greeting-prompt"))
                .andExpect(jsonPath("$.latestVersion.versionNumber").value(1))
                .andExpect(jsonPath("$.latestVersion.status").value("DRAFT"))
                .andReturn();

        Map<?, ?> createResponse = objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class);
        String promptId = createResponse.get("id").toString();

        // 2. Retrieve it
        mockMvc.perform(get("/api/v1/prompts/" + promptId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(promptId))
                .andExpect(jsonPath("$.latestVersion.versionNumber").value(1))
                .andExpect(jsonPath("$.latestVersion.status").value("DRAFT"));

        // 3. Get the version id
        Map<?, ?> getResponse = objectMapper.readValue(
                mockMvc.perform(get("/api/v1/prompts/" + promptId)
                                .header("Authorization", "Bearer " + token))
                        .andReturn().getResponse().getContentAsString(),
                Map.class);
        Map<?, ?> latestVersion = (Map<?, ?>) getResponse.get("latestVersion");
        assertThat(latestVersion).isNotNull();
        assertThat(latestVersion.get("versionNumber")).isEqualTo(1);
        assertThat(latestVersion.get("status")).isEqualTo("DRAFT");

        // 4. Create a second version
        Map<String, String> versionBody = Map.of("content", "Hello, {{name}}! This is version 2.");
        MvcResult versionResult = mockMvc.perform(post("/api/v1/prompts/" + promptId + "/versions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(versionBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.versionNumber").value(2))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();

        Map<?, ?> versionResponse = objectMapper.readValue(versionResult.getResponse().getContentAsString(), Map.class);
        assertThat(versionResponse.get("versionNumber")).isEqualTo(2);
    }
}
