package com.aicontrolplane.service;

import com.aicontrolplane.domain.entity.AuditEvent;
import com.aicontrolplane.repository.AuditEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditEventRepository auditEventRepository;
    private final ObjectMapper objectMapper;

    public void record(String entityType, String entityId, String action, String userId,
                       Object oldValue, Object newValue) {
        AuditEvent event = AuditEvent.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .userId(userId)
                .oldValue(toJson(oldValue))
                .newValue(toJson(newValue))
                .build();
        auditEventRepository.save(event);
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialise audit value to JSON: {}", e.getMessage());
            return value.toString();
        }
    }
}
