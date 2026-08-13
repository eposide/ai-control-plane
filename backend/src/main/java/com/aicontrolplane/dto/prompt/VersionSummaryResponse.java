package com.aicontrolplane.dto.prompt;

import com.aicontrolplane.domain.enums.VersionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionSummaryResponse {
    private UUID id;
    private int versionNumber;
    private VersionStatus status;
    private List<String> publishedEnvironments;
}
