package com.aicontrolplane.dto.publication;

import com.aicontrolplane.domain.enums.EnvironmentName;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RuntimePromptResponse {

    private String promptKey;
    private EnvironmentName environmentName;
    private int versionNumber;
    private String content;
    private String renderedContent;
    private List<String> variables;
}
