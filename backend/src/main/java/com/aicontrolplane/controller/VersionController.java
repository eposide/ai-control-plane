package com.aicontrolplane.controller;

import com.aicontrolplane.dto.prompt.VersionRequest;
import com.aicontrolplane.dto.prompt.VersionResponse;
import com.aicontrolplane.service.VersioningService;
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
@RequestMapping("/api/v1/prompts/{promptId}/versions")
@RequiredArgsConstructor
public class VersionController {

    private final VersioningService versioningService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER','REVIEWER')")
    public ResponseEntity<List<VersionResponse>> listVersions(@PathVariable UUID promptId) {
        return ResponseEntity.ok(versioningService.listVersions(promptId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER')")
    public ResponseEntity<VersionResponse> createVersion(
            @PathVariable UUID promptId,
            @Valid @RequestBody VersionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        VersionResponse response = versioningService.createVersion(promptId, request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{versionId}")
    @PreAuthorize("hasAnyRole('ADMIN','PROMPT_ENGINEER','REVIEWER')")
    public ResponseEntity<VersionResponse> getVersion(
            @PathVariable UUID promptId,
            @PathVariable UUID versionId) {
        return ResponseEntity.ok(versioningService.getVersion(versionId));
    }
}
