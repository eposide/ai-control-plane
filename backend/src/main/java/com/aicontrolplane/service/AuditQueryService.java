package com.aicontrolplane.service;

import com.aicontrolplane.dto.audit.AuditEventResponse;
import com.aicontrolplane.mapper.AuditEventMapper;
import com.aicontrolplane.repository.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditQueryService {

    private final AuditEventRepository auditEventRepository;
    private final AuditEventMapper auditEventMapper;

    public Page<AuditEventResponse> getAuditEvents(String entityType, String entityId, Pageable pageable) {
        if (entityType != null && entityId != null) {
            return auditEventRepository
                    .findByEntityTypeAndEntityIdOrderByTimestampDesc(entityType, entityId, pageable)
                    .map(auditEventMapper::toResponse);
        } else if (entityType != null) {
            return auditEventRepository
                    .findByEntityTypeOrderByTimestampDesc(entityType, pageable)
                    .map(auditEventMapper::toResponse);
        } else {
            return auditEventRepository
                    .findAllByOrderByTimestampDesc(pageable)
                    .map(auditEventMapper::toResponse);
        }
    }
}
