package com.aicontrolplane;

import com.aicontrolplane.repository.EnvironmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SchemaValidationTest {

    @Autowired
    private EnvironmentRepository environmentRepository;

    @Test
    void flywayMigrations_shouldSeedThreeEnvironments() {
        long count = environmentRepository.count();
        assertThat(count).isEqualTo(3);
    }
}
