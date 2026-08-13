package com.aicontrolplane.dto.prompt;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VersionRequest {

    @NotBlank(message = "content is required")
    private String content;

    private Map<String, String> variableDefinitions;
}
