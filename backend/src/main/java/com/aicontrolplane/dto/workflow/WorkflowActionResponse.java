package com.aicontrolplane.dto.workflow;

import com.aicontrolplane.domain.enums.VersionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class WorkflowActionResponse {

    private UUID versionId;
    private VersionStatus newStatus;
    private String message;
}
