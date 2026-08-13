package com.aicontrolplane.config;

import com.aicontrolplane.domain.entity.User;
import com.aicontrolplane.domain.enums.UserRole;
import com.aicontrolplane.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Profile({"dev", "local"})
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            log.info("Users already exist — skipping dev seed.");
            return;
        }

        List<User> seedUsers = List.of(
                buildUser("admin",    "admin@example.com",    "password123", UserRole.ADMIN),
                buildUser("engineer", "engineer@example.com", "password123", UserRole.PROMPT_ENGINEER),
                buildUser("reviewer", "reviewer@example.com", "password123", UserRole.REVIEWER),
                buildUser("consumer", "consumer@example.com", "password123", UserRole.CONSUMER)
        );

        userRepository.saveAll(seedUsers);
        log.info("Dev seed: created {} users.", seedUsers.size());
    }

    private User buildUser(String username, String email, String password, UserRole role) {
        return User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .build();
    }
}
