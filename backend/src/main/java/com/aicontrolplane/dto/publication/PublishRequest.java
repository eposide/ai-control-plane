package com.aicontrolplane.dto.publication;

import com.aicontrolplane.domain.enums.EnvironmentName;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PublishRequest {

    @NotNull(message = "environmentName is required")
    private EnvironmentName environmentName;
}
