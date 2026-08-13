package com.aicontrolplane.service;

import com.aicontrolplane.domain.entity.Publication;
import com.aicontrolplane.domain.enums.EnvironmentName;
import com.aicontrolplane.dto.publication.RuntimePromptResponse;
import com.aicontrolplane.exception.ResourceNotFoundException;
import com.aicontrolplane.repository.PublicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RuntimeService {

    private final PublicationRepository publicationRepository;
    private final TemplatingService templatingService;

    @Transactional(readOnly = true)
    public RuntimePromptResponse getPublishedPrompt(String promptKey, EnvironmentName environment) {
        Publication publication = resolvePublication(promptKey, environment);
        String content = publication.getVersion().getContent();

        return RuntimePromptResponse.builder()
                .promptKey(promptKey)
                .environmentName(environment)
                .versionNumber(publication.getVersion().getVersionNumber())
                .content(content)
                .renderedContent(null)
                .variables(templatingService.extractVariableNames(content))
                .build();
    }

    @Transactional(readOnly = true)
    public RuntimePromptResponse renderPrompt(String promptKey, EnvironmentName environment,
                                              Map<String, String> variables) {
        Publication publication = resolvePublication(promptKey, environment);
        String content = publication.getVersion().getContent();

        Map<String, Object> vars = new HashMap<>();
        if (variables != null) {
            vars.putAll(variables);
        }

        String rendered = templatingService.render(content, vars);

        return RuntimePromptResponse.builder()
                .promptKey(promptKey)
                .environmentName(environment)
                .versionNumber(publication.getVersion().getVersionNumber())
                .content(content)
                .renderedContent(rendered)
                .variables(templatingService.extractVariableNames(content))
                .build();
    }

    private Publication resolvePublication(String promptKey, EnvironmentName environment) {
        return publicationRepository.findTopByPromptKeyAndEnvironmentName(promptKey, environment)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No published version found for prompt '" + promptKey +
                        "' in environment " + environment));
    }
}
