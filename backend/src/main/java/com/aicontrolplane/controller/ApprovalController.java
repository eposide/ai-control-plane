package com.aicontrolplane.controller;

import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.dto.workflow.ApprovalActionRequest;
import com.aicontrolplane.dto.workflow.WorkflowActionResponse;
import com.aicontrolplane.service.WorkflowService;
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
public class ApprovalController {

    private final WorkflowService workflowService;

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('PROMPT_ENGINEER', 'ADMIN')")
    public ResponseEntity<WorkflowActionResponse> submitForReview(
            @PathVariable UUID promptId,
            @PathVariable UUID versionId,
            @AuthenticationPrincipal UserDetails principal) {

        PromptVersion version = workflowService.submitForReview(versionId, principal.getUsername());
        return ResponseEntity.ok(new WorkflowActionResponse(
                version.getId(), version.getStatus(), "Version submitted for review"));
    }

    @PostMapping("/approve")
    @PreAuthorize("hasAnyRole('REVIEWER', 'ADMIN')")
    public ResponseEntity<WorkflowActionResponse> approveVersion(
            @PathVariable UUID promptId,
            @PathVariable UUID versionId,
            @RequestBody(required = false) ApprovalActionRequest body,
            @AuthenticationPrincipal UserDetails principal) {

        String comments = body != null ? body.getComments() : null;
        PromptVersion version = workflowService.approveVersion(versionId, principal.getUsername(), comments);
        return ResponseEntity.ok(new WorkflowActionResponse(
                version.getId(), version.getStatus(), "Version approved"));
    }

    @PostMapping("/reject")
    @PreAuthorize("hasAnyRole('REVIEWER', 'ADMIN')")
    public ResponseEntity<WorkflowActionResponse> rejectVersion(
            @PathVariable UUID promptId,
            @PathVariable UUID versionId,
            @RequestBody(required = false) ApprovalActionRequest body,
            @AuthenticationPrincipal UserDetails principal) {

        String comments = body != null ? body.getComments() : null;
        PromptVersion version = workflowService.rejectVersion(versionId, principal.getUsername(), comments);
        return ResponseEntity.ok(new WorkflowActionResponse(
                version.getId(), version.getStatus(), "Version rejected"));
    }

    @PostMapping("/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkflowActionResponse> archiveVersion(
            @PathVariable UUID promptId,
            @PathVariable UUID versionId,
            @AuthenticationPrincipal UserDetails principal) {

        PromptVersion version = workflowService.archiveVersion(versionId, principal.getUsername());
        return ResponseEntity.ok(new WorkflowActionResponse(
                version.getId(), version.getStatus(), "Version archived"));
    }
}
