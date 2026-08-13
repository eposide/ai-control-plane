package com.aicontrolplane.service;

import com.aicontrolplane.domain.entity.Prompt;
import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.VersionStatus;
import com.aicontrolplane.dto.prompt.VersionRequest;
import com.aicontrolplane.dto.prompt.VersionResponse;
import com.aicontrolplane.exception.ResourceNotFoundException;
import com.aicontrolplane.mapper.VersionMapper;
import com.aicontrolplane.repository.PromptRepository;
import com.aicontrolplane.repository.PromptVersionRepository;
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
public class VersioningService {

    private final PromptRepository promptRepository;
    private final PromptVersionRepository promptVersionRepository;
    private final UserRepository userRepository;
    private final VersionMapper versionMapper;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    @Transactional
    public VersionResponse createVersion(UUID promptId, VersionRequest request, String username) {
        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new ResourceNotFoundException("Prompt", promptId));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        int nextNumber = promptVersionRepository
                .findTopByPromptIdOrderByVersionNumberDesc(promptId)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        PromptVersion version = PromptVersion.builder()
                .prompt(prompt)
                .versionNumber(nextNumber)
                .content(request.getContent())
                .variableDefinitions(toJson(request.getVariableDefinitions()))
                .status(VersionStatus.DRAFT)
                .createdBy(user)
                .build();
        version = promptVersionRepository.save(version);

        auditService.record("PROMPT_VERSION", version.getId().toString(), "CREATE", username, null, request);

        return versionMapper.toResponse(version);
    }

    @Transactional(readOnly = true)
    public VersionResponse getVersion(UUID versionId) {
        PromptVersion version = promptVersionRepository.findById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("PromptVersion", versionId));
        return versionMapper.toResponse(version);
    }

    @Transactional(readOnly = true)
    public List<VersionResponse> listVersions(UUID promptId) {
        if (!promptRepository.existsById(promptId)) {
            throw new ResourceNotFoundException("Prompt", promptId);
        }
        return promptVersionRepository.findByPromptIdOrderByVersionNumberDesc(promptId)
                .stream()
                .map(versionMapper::toResponse)
                .collect(Collectors.toList());
    }

    private String toJson(Map<String, String> map) {
        if (map == null || map.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
