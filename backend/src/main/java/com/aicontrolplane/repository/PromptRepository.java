package com.aicontrolplane.repository;

import com.aicontrolplane.domain.entity.Prompt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PromptRepository extends JpaRepository<Prompt, UUID> {

    Optional<Prompt> findByKey(String key);

    List<Prompt> findAllByOrderByUpdatedAtDesc();
}
