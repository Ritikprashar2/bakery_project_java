package com.bakery.bakery.config;

import com.bakery.bakery.entity.User;
import com.bakery.bakery.enums.Role;
import com.bakery.bakery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initAdmin() {
        return args -> {
            if (!userRepository.existsByEmail("lipika@bakery.com")) {
                userRepository.save(User.builder()
                        .fullName("Admin")
                        .email("lipika@bakery.com")
                        .password(passwordEncoder.encode("lipika@123"))
                        .role(Role.ROLE_ADMIN)
                        .phone("9570770096")
                        .address("Bakery HQ")
                        .build());
            }
        };
    }
}
