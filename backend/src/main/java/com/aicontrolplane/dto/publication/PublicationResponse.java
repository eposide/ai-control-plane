package com.aicontrolplane.dto.publication;

import com.aicontrolplane.domain.enums.EnvironmentName;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class PublicationResponse {

    private UUID id;
    private UUID promptId;
    private String promptKey;
    private UUID versionId;
    private int versionNumber;
    private EnvironmentName environmentName;
    private String publishedBy;
    private Instant publishedAt;
}
