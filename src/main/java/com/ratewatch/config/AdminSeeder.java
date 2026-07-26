package com.ratewatch.config;

import com.ratewatch.domain.entity.User;
import com.ratewatch.domain.enums.Role;
import com.ratewatch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminSeeder implements ApplicationRunner {

    private final AdminSeedProperties props;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(props.password())) {
            log.info("ratewatch.admin.password is not set - skipping admin seeding");
            return;
        }
        if (userRepository.existsByUsername(props.username())) {
            log.debug("Admin user '{}' already exists - skipping seeding", props.username());
            return;
        }
        User admin = User.builder()
            .username(props.username())
            .email(props.email())
            .password(passwordEncoder.encode(props.password()))
            .role(Role.ADMIN)
            .enabled(true)
            .build();
        userRepository.save(admin);
        log.info("Seeded admin user '{}'", props.username());
    }
}
