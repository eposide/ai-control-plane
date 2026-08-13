package com.aicontrolplane.repository;

import com.aicontrolplane.domain.entity.Environment;
import com.aicontrolplane.domain.enums.EnvironmentName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EnvironmentRepository extends JpaRepository<Environment, UUID> {

    Optional<Environment> findByName(EnvironmentName name);
}
