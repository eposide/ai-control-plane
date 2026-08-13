package com.aicontrolplane.service;

import com.aicontrolplane.domain.entity.Prompt;
import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.VersionStatus;
import com.aicontrolplane.dto.prompt.PromptRequest;
import com.aicontrolplane.dto.prompt.PromptResponse;
import com.aicontrolplane.dto.prompt.VersionRequest;
import com.aicontrolplane.dto.prompt.VersionSummaryResponse;
import com.aicontrolplane.exception.ResourceNotFoundException;
import com.aicontrolplane.mapper.PromptMapper;
import com.aicontrolplane.mapper.VersionMapper;
import com.aicontrolplane.repository.PromptRepository;
import com.aicontrolplane.repository.PromptVersionRepository;
import com.aicontrolplane.repository.PublicationRepository;
import com.aicontrolplane.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PromptService {

    private final PromptRepository promptRepository;
    private final PromptVersionRepository promptVersionRepository;
    private final UserRepository userRepository;
    private final PromptMapper promptMapper;
    private final VersionMapper versionMapper;
    private final PublicationRepository publicationRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    @Transactional
    public PromptResponse createPrompt(PromptRequest request, String createdByUsername) {
        User user = loadUser(createdByUsername);

        Prompt prompt = Prompt.builder()
                .key(request.getKey())
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .createdBy(user)
                .build();
        prompt = promptRepository.save(prompt);

        PromptVersion version = PromptVersion.builder()
                .prompt(prompt)
                .versionNumber(1)
                .content("")
                .status(VersionStatus.DRAFT)
                .createdBy(user)
                .build();
        promptVersionRepository.save(version);

        auditService.record("PROMPT", prompt.getId().toString(), "CREATE", createdByUsername, null, request);

        PromptResponse response = promptMapper.toResponse(prompt);
        response.setLatestVersion(versionMapper.toSummary(version));
        return response;
    }

    @Transactional
    public PromptResponse updatePromptMetadata(UUID id, PromptRequest request, String username) {
        Prompt prompt = loadPrompt(id);
        PromptRequest old = new PromptRequest(prompt.getName(), prompt.getKey(), prompt.getDescription(), prompt.getCategory());

        prompt.setName(request.getName());
        prompt.setDescription(request.getDescription());
        prompt.setCategory(request.getCategory());
        prompt = promptRepository.save(prompt);

        auditService.record("PROMPT", prompt.getId().toString(), "UPDATE", username, old, request);

        PromptResponse response = promptMapper.toResponse(prompt);
        promptVersionRepository.findTopByPromptIdOrderByVersionNumberDesc(prompt.getId())
                .ifPresent(v -> response.setLatestVersion(toSummaryWithEnvs(v)));
        return response;
    }

    @Transactional(readOnly = true)
    public PromptResponse getPrompt(UUID id) {
        Prompt prompt = loadPrompt(id);
        PromptResponse response = promptMapper.toResponse(prompt);
        promptVersionRepository.findTopByPromptIdOrderByVersionNumberDesc(prompt.getId())
                .ifPresent(v -> response.setLatestVersion(toSummaryWithEnvs(v)));
        return response;
    }

    @Transactional(readOnly = true)
    public List<PromptResponse> listPrompts() {
        return promptRepository.findAllByOrderByUpdatedAtDesc().stream()
                .map(prompt -> {
                    PromptResponse response = promptMapper.toResponse(prompt);
                    promptVersionRepository.findTopByPromptIdOrderByVersionNumberDesc(prompt.getId())
                            .ifPresent(v -> response.setLatestVersion(toSummaryWithEnvs(v)));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void archivePrompt(UUID id, String username) {
        Prompt prompt = loadPrompt(id);
        auditService.record("PROMPT", prompt.getId().toString(), "ARCHIVE", username, prompt.getName(), null);
        // Mark all DRAFT versions as ARCHIVED
        promptVersionRepository.findByPromptIdOrderByVersionNumberDesc(prompt.getId())
                .stream()
                .filter(v -> v.getStatus() == VersionStatus.DRAFT)
                .forEach(v -> {
                    v.setStatus(VersionStatus.ARCHIVED);
                    promptVersionRepository.save(v);
                });
        // Archive the prompt itself (use deletion semantics: we don't add an archived flag to Prompt entity
        // per the plan — so we simply record the audit; callers treat archived as soft-deleted)
        promptRepository.delete(prompt);
    }

    @Transactional
    public PromptResponse clonePrompt(UUID id, String username) {
        User user = loadUser(username);
        Prompt original = loadPrompt(id);

        String cloneKey = original.getKey() + "-copy";
        // Ensure key uniqueness by appending a counter when needed
        if (promptRepository.findByKey(cloneKey).isPresent()) {
            int counter = 2;
            while (promptRepository.findByKey(cloneKey + "-" + counter).isPresent()) {
                counter++;
            }
            cloneKey = cloneKey + "-" + counter;
        }

        Prompt clone = Prompt.builder()
                .key(cloneKey)
                .name(original.getName() + " (copy)")
                .description(original.getDescription())
                .category(original.getCategory())
                .createdBy(user)
                .build();
        clone = promptRepository.save(clone);

        // Copy the latest version content into a new DRAFT version 1
        String content = promptVersionRepository
                .findTopByPromptIdOrderByVersionNumberDesc(original.getId())
                .map(PromptVersion::getContent)
                .orElse("");

        PromptVersion cloneVersion = PromptVersion.builder()
                .prompt(clone)
                .versionNumber(1)
                .content(content)
                .status(VersionStatus.DRAFT)
                .createdBy(user)
                .build();
        promptVersionRepository.save(cloneVersion);

        auditService.record("PROMPT", clone.getId().toString(), "CLONE", username, original.getId().toString(), clone.getId().toString());

        PromptResponse response = promptMapper.toResponse(clone);
        response.setLatestVersion(versionMapper.toSummary(cloneVersion));
        return response;
    }

    private VersionSummaryResponse toSummaryWithEnvs(PromptVersion v) {
        VersionSummaryResponse summary = versionMapper.toSummary(v);
        List<String> envs = publicationRepository.findByVersionId(v.getId())
                .stream()
                .map(pub -> pub.getEnvironment().getName().name())
                .collect(Collectors.toList());
        summary.setPublishedEnvironments(envs);
        return summary;
    }

    private Prompt loadPrompt(UUID id) {
        return promptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prompt", id));
    }

    private User loadUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private String toJson(Object value) {
        if (value == null) return null;
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return value.toString();
        }
    }
}
