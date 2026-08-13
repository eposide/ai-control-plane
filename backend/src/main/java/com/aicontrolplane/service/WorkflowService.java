package com.aicontrolplane.service;

import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.ApprovalStatus;
import com.aicontrolplane.domain.enums.VersionStatus;
import com.aicontrolplane.exception.ResourceNotFoundException;
import com.aicontrolplane.exception.WorkflowException;
import com.aicontrolplane.repository.PromptVersionRepository;
import com.aicontrolplane.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final PromptVersionRepository promptVersionRepository;
    private final UserRepository userRepository;
    private final ApprovalService approvalService;
    private final AuditService auditService;

    @Transactional
    public PromptVersion submitForReview(UUID versionId, String username) {
        PromptVersion version = loadVersion(versionId);
        validateTransition(version.getStatus(), VersionStatus.IN_REVIEW);

        User user = loadUser(username);
        version.setStatus(VersionStatus.IN_REVIEW);
        promptVersionRepository.save(version);

        approvalService.createApprovalRequest(version, user);

        auditService.record("PROMPT_VERSION", versionId.toString(), "SUBMIT_FOR_REVIEW",
                username, VersionStatus.DRAFT.name(), VersionStatus.IN_REVIEW.name());

        return version;
    }

    @Transactional
    public PromptVersion approveVersion(UUID versionId, String reviewerUsername, String comments) {
        PromptVersion version = loadVersion(versionId);
        validateTransition(version.getStatus(), VersionStatus.APPROVED);

        User reviewer = loadUser(reviewerUsername);
        version.setStatus(VersionStatus.APPROVED);
        promptVersionRepository.save(version);

        approvalService.updateApprovalRequest(versionId, ApprovalStatus.APPROVED, reviewer, comments);

        auditService.record("PROMPT_VERSION", versionId.toString(), "APPROVE",
                reviewerUsername, VersionStatus.IN_REVIEW.name(), VersionStatus.APPROVED.name());

        return version;
    }

    @Transactional
    public PromptVersion rejectVersion(UUID versionId, String reviewerUsername, String comments) {
        PromptVersion version = loadVersion(versionId);
        validateTransition(version.getStatus(), VersionStatus.DRAFT);

        User reviewer = loadUser(reviewerUsername);
        version.setStatus(VersionStatus.DRAFT);
        promptVersionRepository.save(version);

        approvalService.updateApprovalRequest(versionId, ApprovalStatus.REJECTED, reviewer, comments);

        auditService.record("PROMPT_VERSION", versionId.toString(), "REJECT",
                reviewerUsername, VersionStatus.IN_REVIEW.name(), VersionStatus.DRAFT.name());

        return version;
    }

    @Transactional
    public PromptVersion archiveVersion(UUID versionId, String username) {
        PromptVersion version = loadVersion(versionId);
        validateTransition(version.getStatus(), VersionStatus.ARCHIVED);

        version.setStatus(VersionStatus.ARCHIVED);
        promptVersionRepository.save(version);

        auditService.record("PROMPT_VERSION", versionId.toString(), "ARCHIVE",
                username, VersionStatus.PUBLISHED.name(), VersionStatus.ARCHIVED.name());

        return version;
    }

    private void validateTransition(VersionStatus current, VersionStatus target) {
        boolean valid = switch (target) {
            case IN_REVIEW -> current == VersionStatus.DRAFT;
            case APPROVED  -> current == VersionStatus.IN_REVIEW;
            case DRAFT     -> current == VersionStatus.IN_REVIEW;   // rejection path
            case PUBLISHED -> current == VersionStatus.APPROVED;
            case ARCHIVED  -> current == VersionStatus.PUBLISHED;
        };
        if (!valid) {
            throw new WorkflowException(
                    "Invalid workflow transition: cannot move from " + current + " to " + target);
        }
    }

    private PromptVersion loadVersion(UUID id) {
        return promptVersionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PromptVersion", id));
    }

    private User loadUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
