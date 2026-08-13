package com.aicontrolplane;

import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.UserRole;
import com.aicontrolplane.repository.ApprovalRequestRepository;
import com.aicontrolplane.repository.PromptRepository;
import com.aicontrolplane.repository.PromptVersionRepository;
import com.aicontrolplane.repository.PublicationRepository;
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
class PublicationAndRuntimeIntegrationTest {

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
    private PublicationRepository publicationRepository;

    @Autowired
    private ApprovalRequestRepository approvalRequestRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String engineerToken;
    private String reviewerToken;

    @BeforeEach
    void setUp() throws Exception {
        publicationRepository.deleteAll();
        approvalRequestRepository.deleteAll();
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

        User reviewer = User.builder()
                .username("reviewer")
                .email("reviewer@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(UserRole.REVIEWER)
                .build();
        userRepository.save(reviewer);

        engineerToken = obtainToken("engineer", "password123");
        reviewerToken = obtainToken("reviewer", "password123");
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private String obtainToken(String username, String password) throws Exception {
        Map<String, String> body = Map.of("username", username, "password", password);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        Map<?, ?> response = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        return response.get("token").toString();
    }

    /**
     * Creates a prompt with a named version containing the given content.
     * Returns the response map from the version creation call (contains id, versionNumber, status).
     * Also populates a helper map with "promptId" and "versionId".
     */
    private Map<String, String> createPromptWithContent(String name, String key, String content) throws Exception {
        // 1. Create the prompt (initial version 1 with empty content)
        Map<String, String> promptBody = Map.of("name", name, "key", key);
        MvcResult promptResult = mockMvc.perform(post("/api/v1/prompts")
                        .header("Authorization", "Bearer " + engineerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promptBody)))
                .andExpect(status().isCreated())
                .andReturn();
        Map<?, ?> promptResponse = objectMapper.readValue(promptResult.getResponse().getContentAsString(), Map.class);
        String promptId = promptResponse.get("id").toString();

        // 2. Create a version with the actual content
        Map<String, String> versionBody = Map.of("content", content);
        MvcResult versionResult = mockMvc.perform(post("/api/v1/prompts/" + promptId + "/versions")
                        .header("Authorization", "Bearer " + engineerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(versionBody)))
                .andExpect(status().isCreated())
                .andReturn();
        Map<?, ?> versionResponse = objectMapper.readValue(versionResult.getResponse().getContentAsString(), Map.class);
        String versionId = versionResponse.get("id").toString();

        return Map.of("promptId", promptId, "versionId", versionId);
    }

    /** Submits version for review → approves it → publishes to PROD. Returns publication response. */
    private Map<?, ?> submitApproveAndPublish(String promptId, String versionId) throws Exception {
        // Submit
        mockMvc.perform(post("/api/v1/prompts/" + promptId + "/versions/" + versionId + "/submit")
                        .header("Authorization", "Bearer " + engineerToken))
                .andExpect(status().isOk());

        // Approve
        mockMvc.perform(post("/api/v1/prompts/" + promptId + "/versions/" + versionId + "/approve")
                        .header("Authorization", "Bearer " + reviewerToken))
                .andExpect(status().isOk());

        // Publish to PROD
        Map<String, String> publishBody = Map.of("environmentName", "PROD");
        MvcResult result = mockMvc.perform(post("/api/v1/prompts/" + promptId + "/versions/" + versionId + "/publish")
                        .header("Authorization", "Bearer " + engineerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(publishBody)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
    }

    // ── tests ─────────────────────────────────────────────────────────────────

    @Test
    void publish_andGetPublishedPrompt_returnsCorrectContent() throws Exception {
        // 1. Create prompt with content
        Map<String, String> ids = createPromptWithContent("Hello Prompt", "hello-prompt", "Hello World content");
        String promptId = ids.get("promptId");
        String versionId = ids.get("versionId");

        // 2. Submit → approve → publish
        Map<?, ?> publication = submitApproveAndPublish(promptId, versionId);
        assertThat(publication.get("environmentName")).isEqualTo("PROD");
        assertThat(publication.get("promptKey")).isEqualTo("hello-prompt");

        // 3. GET runtime endpoint without auth → 200 and correct content
        mockMvc.perform(get("/api/v1/runtime/prompts/hello-prompt")
                        .param("environment", "PROD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promptKey").value("hello-prompt"))
                .andExpect(jsonPath("$.environmentName").value("PROD"))
                .andExpect(jsonPath("$.content").value("Hello World content"))
                .andExpect(jsonPath("$.renderedContent").doesNotExist());
    }

    @Test
    void runtime_getPrompt_defaultsEnvironmentToProd() throws Exception {
        Map<String, String> ids = createPromptWithContent("Prod Default Prompt", "prod-default-prompt", "Prod content");
        submitApproveAndPublish(ids.get("promptId"), ids.get("versionId"));

        // No environment param → defaults to PROD
        mockMvc.perform(get("/api/v1/runtime/prompts/prod-default-prompt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environmentName").value("PROD"));
    }

    @Test
    void renderPrompt_withVariables_returnsRenderedContent() throws Exception {
        // 1. Create prompt with Mustache template
        Map<String, String> ids = createPromptWithContent("Greeting Prompt", "greeting-prompt", "Hello {{name}}");
        String promptId = ids.get("promptId");
        String versionId = ids.get("versionId");

        // 2. Submit → approve → publish
        submitApproveAndPublish(promptId, versionId);

        // 3. POST render with variables → renderedContent = "Hello World"
        Map<String, Object> renderBody = Map.of("variables", Map.of("name", "World"));
        mockMvc.perform(post("/api/v1/runtime/prompts/greeting-prompt/render")
                        .param("environment", "PROD")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(renderBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promptKey").value("greeting-prompt"))
                .andExpect(jsonPath("$.content").value("Hello {{name}}"))
                .andExpect(jsonPath("$.renderedContent").value("Hello World"));
    }

    @Test
    void runtime_getUnpublishedPrompt_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/runtime/prompts/nonexistent-prompt")
                        .param("environment", "PROD"))
                .andExpect(status().isNotFound());
    }

    @Test
    void publishVersion_withNonApprovedVersion_returns400() throws Exception {
        // Create a prompt and use its initial DRAFT version (no content creation needed)
        Map<String, String> promptBody = Map.of("name", "Draft Prompt", "key", "draft-prompt-pub");
        MvcResult promptResult = mockMvc.perform(post("/api/v1/prompts")
                        .header("Authorization", "Bearer " + engineerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promptBody)))
                .andExpect(status().isCreated())
                .andReturn();
        Map<?, ?> promptResponse = objectMapper.readValue(promptResult.getResponse().getContentAsString(), Map.class);
        String promptId = promptResponse.get("id").toString();
        Map<?, ?> latestVersion = (Map<?, ?>) promptResponse.get("latestVersion");
        String versionId = latestVersion.get("id").toString();

        // Attempt to publish a DRAFT version directly → should 400
        Map<String, String> publishBody = Map.of("environmentName", "PROD");
        mockMvc.perform(post("/api/v1/prompts/" + promptId + "/versions/" + versionId + "/publish")
                        .header("Authorization", "Bearer " + engineerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(publishBody)))
                .andExpect(status().isBadRequest());
    }
}
