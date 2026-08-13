package com.aicontrolplane.repository;

import com.aicontrolplane.domain.entity.Publication;
import com.aicontrolplane.domain.enums.EnvironmentName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PublicationRepository extends JpaRepository<Publication, UUID> {

    @Query("SELECT p FROM Publication p " +
           "WHERE p.prompt.key = :key AND p.environment.name = :envName " +
           "ORDER BY p.publishedAt DESC")
    Optional<Publication> findTopByPromptKeyAndEnvironmentName(
            @Param("key") String key,
            @Param("envName") EnvironmentName envName);

    Optional<Publication> findTopByPromptIdAndEnvironmentIdOrderByPublishedAtDesc(
            UUID promptId, UUID environmentId);

    List<Publication> findByVersionId(UUID versionId);
}
