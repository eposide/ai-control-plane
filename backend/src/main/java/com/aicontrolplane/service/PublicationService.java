package com.aicontrolplane.service;

import com.aicontrolplane.domain.entity.*;
import com.aicontrolplane.domain.enums.EnvironmentName;
import com.aicontrolplane.domain.enums.VersionStatus;
import com.aicontrolplane.dto.publication.PublicationResponse;
import com.aicontrolplane.exception.ResourceNotFoundException;
import com.aicontrolplane.exception.WorkflowException;
import com.aicontrolplane.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublicationService {

    private final PromptVersionRepository promptVersionRepository;
    private final PromptRepository promptRepository;
    private final EnvironmentRepository environmentRepository;
    private final PublicationRepository publicationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @Transactional
    public PublicationResponse publishVersion(UUID promptId, UUID versionId,
                                              EnvironmentName environmentName,
                                              String publishedByUsername) {

        PromptVersion version = promptVersionRepository.findById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("PromptVersion", versionId));

        if (version.getStatus() != VersionStatus.APPROVED) {
            throw new WorkflowException(
                    "Cannot publish version with status " + version.getStatus() +
                    "; version must be APPROVED before publishing");
        }

        Prompt prompt = promptRepository.findById(promptId)
                .orElseThrow(() -> new ResourceNotFoundException("Prompt", promptId));

        Environment environment = environmentRepository.findByName(environmentName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Environment not found: " + environmentName));

        User publishedBy = userRepository.findByUsername(publishedByUsername)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + publishedByUsername));

        // Update version status to PUBLISHED
        version.setStatus(VersionStatus.PUBLISHED);
        promptVersionRepository.save(version);

        // Upsert the publication row (one active publication per prompt+environment)
        Publication publication = publicationRepository
                .findTopByPromptIdAndEnvironmentIdOrderByPublishedAtDesc(
                        promptId, environment.getId())
                .orElse(Publication.builder()
                        .prompt(prompt)
                        .environment(environment)
                        .build());

        publication.setVersion(version);
        publication.setPublishedBy(publishedBy);
        publication.setPublishedAt(Instant.now());
        publicationRepository.save(publication);

        auditService.record("PROMPT_VERSION", versionId.toString(), "PUBLISHED",
                publishedByUsername, VersionStatus.APPROVED.name(), VersionStatus.PUBLISHED.name());

        return PublicationResponse.builder()
                .id(publication.getId())
                .promptId(prompt.getId())
                .promptKey(prompt.getKey())
                .versionId(version.getId())
                .versionNumber(version.getVersionNumber())
                .environmentName(environmentName)
                .publishedBy(publishedByUsername)
                .publishedAt(publication.getPublishedAt())
                .build();
    }
}
