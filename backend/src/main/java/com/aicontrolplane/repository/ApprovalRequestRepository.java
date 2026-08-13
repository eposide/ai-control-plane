package com.aicontrolplane.repository;

import com.aicontrolplane.domain.entity.ApprovalRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, UUID> {

    Optional<ApprovalRequest> findByVersionId(UUID versionId);
}
