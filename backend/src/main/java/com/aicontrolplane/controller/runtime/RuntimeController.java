package com.aicontrolplane.controller.runtime;

import com.aicontrolplane.domain.enums.EnvironmentName;
import com.aicontrolplane.dto.publication.RenderRequest;
import com.aicontrolplane.dto.publication.RuntimePromptResponse;
import com.aicontrolplane.service.RuntimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/runtime/prompts")
@RequiredArgsConstructor
public class RuntimeController {

    private final RuntimeService runtimeService;

    @GetMapping("/{key}")
    public ResponseEntity<RuntimePromptResponse> getPublishedPrompt(
            @PathVariable String key,
            @RequestParam(defaultValue = "PROD") EnvironmentName environment) {

        RuntimePromptResponse response = runtimeService.getPublishedPrompt(key, environment);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{key}/render")
    public ResponseEntity<RuntimePromptResponse> renderPrompt(
            @PathVariable String key,
            @RequestParam(defaultValue = "PROD") EnvironmentName environment,
            @RequestBody(required = false) RenderRequest body) {

        Map<String, String> variables = (body != null && body.getVariables() != null)
                ? body.getVariables()
                : Collections.emptyMap();

        RuntimePromptResponse response = runtimeService.renderPrompt(key, environment, variables);
        return ResponseEntity.ok(response);
    }
}
