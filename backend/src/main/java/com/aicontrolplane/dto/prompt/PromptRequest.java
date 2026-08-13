package com.aicontrolplane.dto.prompt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromptRequest {

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "key is required")
    @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "key must be a slug (lowercase letters, digits, hyphens)")
    private String key;

    private String description;

    private String category;
}
