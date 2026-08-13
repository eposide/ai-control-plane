package com.aicontrolplane.service;

import com.aicontrolplane.domain.entity.ApprovalRequest;
import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.ApprovalStatus;
import com.aicontrolplane.exception.ResourceNotFoundException;
import com.aicontrolplane.repository.ApprovalRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalRequestRepository approvalRequestRepository;

    @Transactional
    public ApprovalRequest createApprovalRequest(PromptVersion version, User requestedBy) {
        ApprovalRequest request = ApprovalRequest.builder()
                .version(version)
                .requestedBy(requestedBy)
                .status(ApprovalStatus.PENDING)
                .build();
        return approvalRequestRepository.save(request);
    }

    @Transactional
    public ApprovalRequest updateApprovalRequest(UUID versionId, ApprovalStatus status,
                                                  User reviewedBy, String comments) {
        ApprovalRequest request = approvalRequestRepository.findByVersionId(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("ApprovalRequest for version", versionId));
        request.setStatus(status);
        request.setReviewedBy(reviewedBy);
        request.setComments(comments);
        request.setReviewedAt(Instant.now());
        return approvalRequestRepository.save(request);
    }
}
