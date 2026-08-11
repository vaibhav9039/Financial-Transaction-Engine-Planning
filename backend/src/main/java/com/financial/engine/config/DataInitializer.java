package com.financial.engine.config;

import com.financial.engine.domain.Role;
import com.financial.engine.domain.User;
import com.financial.engine.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Ensure Superadmin user exists (GLOBAL Region)
        userRepository.findByUsername("admin").ifPresentOrElse(
                user -> {
                    user.setPassword(passwordEncoder.encode("Admin@123456"));
                    user.setRole(Role.SUPERADMIN);
                    user.setRegion("GLOBAL");
                    user.setPermissions("EXECUTE_TRANSFERS,RESERVE_FUNDS,OVERRIDE_RISK,MANAGE_ACCOUNTS,VIEW_REPORTS,MANAGE_USERS");
                    user.setEnabled(true);
                    userRepository.save(user);
                },
                () -> {
                    User admin = User.builder()
                            .username("admin")
                            .email("admin@financialengine.com")
                            .password(passwordEncoder.encode("Admin@123456"))
                            .role(Role.SUPERADMIN)
                            .region("GLOBAL")
                            .permissions("EXECUTE_TRANSFERS,RESERVE_FUNDS,OVERRIDE_RISK,MANAGE_ACCOUNTS,VIEW_REPORTS,MANAGE_USERS")
                            .enabled(true)
                            .build();
                    userRepository.save(admin);
                }
        );

        // Ensure US-EAST Regional Operator exists
        createOrUpdateOperator("us_operator", "us_op@financialengine.com", "US-EAST", "EXECUTE_TRANSFERS,VIEW_REPORTS");

        // Ensure EU-WEST Regional Operator exists
        createOrUpdateOperator("eu_operator", "eu_op@financialengine.com", "EU-WEST", "EXECUTE_TRANSFERS,VIEW_REPORTS");

        // Ensure APAC-INDIA Regional Operator exists
        createOrUpdateOperator("apac_operator", "apac_op@financialengine.com", "APAC-INDIA", "EXECUTE_TRANSFERS,VIEW_REPORTS");
    }

    private void createOrUpdateOperator(String username, String email, String region, String permissions) {
        userRepository.findByUsername(username).ifPresentOrElse(
                user -> {
                    user.setPassword(passwordEncoder.encode("Operator@123456"));
                    user.setRole(Role.OPERATOR);
                    user.setRegion(region);
                    user.setPermissions(permissions);
                    user.setEnabled(true);
                    userRepository.save(user);
                    log.info("Initialized Regional Operator '{}' [Region: {}]", username, region);
                },
                () -> {
                    User op = User.builder()
                            .username(username)
                            .email(email)
                            .password(passwordEncoder.encode("Operator@123456"))
                            .role(Role.OPERATOR)
                            .region(region)
                            .permissions(permissions)
                            .enabled(true)
                            .build();
                    userRepository.save(op);
                    log.info("Created Regional Operator '{}' [Region: {}]", username, region);
                }
        );
    }
}
