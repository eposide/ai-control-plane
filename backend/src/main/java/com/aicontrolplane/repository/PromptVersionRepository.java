package com.aicontrolplane.repository;

import com.aicontrolplane.domain.entity.PromptVersion;
import com.aicontrolplane.domain.enums.VersionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PromptVersionRepository extends JpaRepository<PromptVersion, UUID> {

    List<PromptVersion> findByPromptIdOrderByVersionNumberDesc(UUID promptId);

    List<PromptVersion> findByPromptIdAndStatus(UUID promptId, VersionStatus status);

    Optional<PromptVersion> findTopByPromptIdOrderByVersionNumberDesc(UUID promptId);
}
