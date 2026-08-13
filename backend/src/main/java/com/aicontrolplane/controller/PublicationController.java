package com.aicontrolplane.controller;

import com.aicontrolplane.dto.publication.PublicationResponse;
import com.aicontrolplane.dto.publication.PublishRequest;
import com.aicontrolplane.service.PublicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/prompts/{promptId}/versions/{versionId}")
@RequiredArgsConstructor
public class PublicationController {

    private final PublicationService publicationService;

    @PostMapping("/publish")
    @PreAuthorize("hasAnyRole('PROMPT_ENGINEER', 'ADMIN')")
    public ResponseEntity<PublicationResponse> publishVersion(
            @PathVariable UUID promptId,
            @PathVariable UUID versionId,
            @Valid @RequestBody PublishRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        PublicationResponse response = publicationService.publishVersion(
                promptId, versionId, request.getEnvironmentName(), principal.getUsername());

        return ResponseEntity.ok(response);
    }
}
