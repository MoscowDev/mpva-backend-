package com.mpva.user.infrastructure.persistence;

import com.mpva.security.Role;
import com.mpva.user.domain.aggregate.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminDataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.default.email:admin@propertify.com}")
    private String adminEmail;

    @Value("${admin.default.password:Admin@12345!}")
    private String adminPassword;

    public AdminDataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.existsByEmailAndDeletedFalse(adminEmail)) {
            log.info("Default admin user [{}] already exists. Skipping seed.", adminEmail);
            return;
        }

        log.info("No default admin found. Seeding initial admin account: {}", adminEmail);

        // Using standard User registration logic
        User adminUser = User.register(
                adminEmail,
                "+2348000000000", // Default Nigerian phone number
                passwordEncoder.encode(adminPassword),
                "System",
                "Administrator",
                Role.ADMINISTRATOR
        );

        // Auto-verify the admin account
        adminUser.activate();
        
        userRepository.save(adminUser);
        
        log.info("Successfully seeded default Administrator account.");
    }
}
