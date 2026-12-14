package com.project1.StudentManagement.config;

import com.project1.StudentManagement.model.Users;
import com.project1.StudentManagement.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadSampleData(
            UsersRepository usersRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.admin.enabled:false}") boolean enabled,
            @Value("${app.seed.admin.username:Admin}") String adminUsername,
            @Value("${app.seed.admin.password:}") String adminPassword) {

        return args -> {
            if (!enabled) {
                return;
            }

            if (adminPassword == null || adminPassword.isBlank()) {
                throw new IllegalStateException(
                        "Missing admin password: set app.seed.admin.password or APP_SEED_ADMIN_PASSWORD."
                );
            }

            if (!usersRepository.existsByUsername(adminUsername)) {
                Users user = new Users();
                user.setUsername(adminUsername);
                user.setPassword(passwordEncoder.encode(adminPassword));
                user.setActive(true);
                usersRepository.save(user);
            }
        };
    }
}