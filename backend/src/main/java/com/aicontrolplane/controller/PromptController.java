package com.aicontrolplane.controller;

import com.aicontrolplane.dto.prompt.PromptRequest;
import com.aicontrolplane.dto.prompt.PromptResponse;
import com.aicontrolplane.service.PromptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/prompts")
@RequiredArgsConstructor
public class PromptController {

    private final PromptService promptService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER','REVIEWER')")
    public ResponseEntity<List<PromptResponse>> listPrompts() {
        return ResponseEntity.ok(promptService.listPrompts());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER')")
    public ResponseEntity<PromptResponse> createPrompt(
            @Valid @RequestBody PromptRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        PromptResponse response = promptService.createPrompt(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER','REVIEWER')")
    public ResponseEntity<PromptResponse> getPrompt(@PathVariable UUID id) {
        return ResponseEntity.ok(promptService.getPrompt(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER')")
    public ResponseEntity<PromptResponse> updateMetadata(
            @PathVariable UUID id,
            @Valid @RequestBody PromptRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(promptService.updatePromptMetadata(id, request, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> archivePrompt(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        promptService.archivePrompt(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/clone")
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER')")
    public ResponseEntity<PromptResponse> clonePrompt(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        PromptResponse response = promptService.clonePrompt(id, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
