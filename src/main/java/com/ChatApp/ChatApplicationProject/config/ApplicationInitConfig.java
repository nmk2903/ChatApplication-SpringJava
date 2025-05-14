package com.ChatApp.ChatApplicationProject.config;

import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.enums.Role;
import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitConfig {

    PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                var roles = new HashSet<String>();
                roles.add(Role.ADMIN.name());
                User u = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("123"))
                        .status(UserStatus.ONLINE)
                        //.roles(roles)
                        .build();
                userRepository.save(u);
                log.warn("Đã tạo user admin với password mặc định");
            }
        };
    }
}
