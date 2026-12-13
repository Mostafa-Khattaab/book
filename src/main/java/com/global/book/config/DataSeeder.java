package com.global.book.config;

import com.global.book.entity.AppUser;
import com.global.book.entity.Role;
import com.global.book.repository.RoleRepo;
import com.global.book.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initUsers() {
        return args -> {
            Role userRole = roleRepo.findByName("USER")
                    .orElseGet(() -> roleRepo.save(new Role(null, "USER")));

            Role adminRole = roleRepo.findByName("ADMIN")
                    .orElseGet(() -> roleRepo.save(new Role(null, "ADMIN")));

            if (userRepo.findByUsername("mostafa").isEmpty()) {
                AppUser regularUser = AppUser.builder()
                        .username("mostafa")
                        .password(passwordEncoder.encode("1234"))
                        .roles(Set.of(userRole))
                        .build();
                userRepo.save(regularUser);
            }

            if (userRepo.findByUsername("admin").isEmpty()) {
                AppUser adminUser = AppUser.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .roles(Set.of(adminRole, userRole))
                        .build();
                userRepo.save(adminUser);
            }
        };
    }
}