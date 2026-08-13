package com.aicontrolplane.dto.prompt;

import com.aicontrolplane.domain.enums.VersionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionResponse {
    private UUID id;
    private int versionNumber;
    private String content;
    private Map<String, String> variableDefinitions;
    private VersionStatus status;
    private String createdBy;
    private Instant createdAt;
}
