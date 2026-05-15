package com.fixitnow.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;

import java.time.LocalDateTime;

/**
 * Admin Initializer - Creates default admin user on application startup
 * This ensures there is always one admin account available
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Default admin credentials
    private static final String ADMIN_EMAIL = "adminfixitnow@gmail.com";
    private static final String ADMIN_PASSWORD = "admin@1234";
    private static final String ADMIN_NAME = "System Administrator";

    @Override
    public void run(String... args) throws Exception {
        // Check if admin already exists
        if (!userRepository.existsByEmail(ADMIN_EMAIL)) {
            createDefaultAdmin();
            System.out.println("========================================");
            System.out.println("✅ DEFAULT ADMIN CREATED");
            System.out.println("========================================");
            System.out.println("Email: " + ADMIN_EMAIL);
            System.out.println("Password: " + ADMIN_PASSWORD);
            System.out.println("========================================");
            System.out.println("⚠️  IMPORTANT: Change the password after first login!");
            System.out.println("========================================");
        } else {
            System.out.println("========================================");
            System.out.println("✅ ADMIN ALREADY EXISTS");
            System.out.println("========================================");
            System.out.println("Email: " + ADMIN_EMAIL);
            System.out.println("Password: " + ADMIN_PASSWORD);
            System.out.println("========================================");
        }
    }

    private void createDefaultAdmin() {
        User admin = new User();
        admin.setName(ADMIN_NAME);
        admin.setEmail(ADMIN_EMAIL);
        admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.setRole(User.Role.ADMIN);
        admin.setIsActive(true);
        admin.setIsVerified(true);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setPhone("+91-1234567890");
        admin.setLocation("Hyderabad, Telangana");
        
        userRepository.save(admin);
    }
}
