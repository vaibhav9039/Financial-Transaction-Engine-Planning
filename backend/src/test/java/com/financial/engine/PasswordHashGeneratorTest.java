package com.financial.engine;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGeneratorTest {

    @Test
    public void generateHashes() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String adminHash = encoder.encode("Admin@123456");
        String operatorHash = encoder.encode("Operator@123456");

        System.out.println("ADMIN_HASH: " + adminHash);
        System.out.println("OPERATOR_HASH: " + operatorHash);
    }
}
