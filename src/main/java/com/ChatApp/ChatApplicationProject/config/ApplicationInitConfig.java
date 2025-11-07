package com.ChatApp.ChatApplicationProject.config;

import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.entity.Role;
import com.ChatApp.ChatApplicationProject.enums.RoleEnum;
import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import com.ChatApp.ChatApplicationProject.repository.RoleRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitConfig {

    PasswordEncoder passwordEncoder;

    //Khoi tao mac dinh tai khoan admin va cac role
    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
        return args -> {
            // Tạo các role nếu chưa có
            if (!roleRepository.existsById(RoleEnum.USER.name())) {
                roleRepository.save(Role.builder()
                        .name(RoleEnum.USER.name())
                        .description("Role của người dùng")
                        .build());
            }

            if (!roleRepository.existsById(RoleEnum.ADMIN.name())) {
                roleRepository.save(Role.builder()
                        .name(RoleEnum.ADMIN.name())
                        .description("Role của quản trị viên")
                        .build());
            }

            if (userRepository.findByUsername("admin").isEmpty()) {
                User u = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("123"))
                        .fullName("Admin")
                        .status(UserStatus.ONLINE)
                        .roles(Set.of(roleRepository.findByName(RoleEnum.ADMIN.name())))
                        .build();
                userRepository.save(u);
                log.warn("Đã tạo user admin với password mặc định");
            }
        };
    }
}
