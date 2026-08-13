package com.aicontrolplane.repository;

import com.aicontrolplane.domain.entity.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {

    List<AuditEvent> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, String entityId);

    Page<AuditEvent> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, String entityId, Pageable pageable);

    Page<AuditEvent> findByEntityTypeOrderByTimestampDesc(String entityType, Pageable pageable);

    Page<AuditEvent> findAllByOrderByTimestampDesc(Pageable pageable);
}
