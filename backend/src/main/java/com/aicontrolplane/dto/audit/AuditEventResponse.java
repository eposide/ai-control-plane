package com.aicontrolplane.dto.audit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEventResponse {

    private UUID id;
    private String entityType;
    private String entityId;
    private String action;
    private String userId;
    private String oldValue;
    private String newValue;
    private Instant timestamp;
}
