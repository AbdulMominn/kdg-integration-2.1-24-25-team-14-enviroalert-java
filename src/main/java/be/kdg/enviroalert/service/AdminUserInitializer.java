package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.domain.Role;
import be.kdg.enviroalert.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Ensures a default admin user exists in the database.
 */
@Component
public class AdminUserInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Initializes the AdminUserInitializer with required dependencies.
     */
    @Autowired
    public AdminUserInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a default admin user if it does not already exist.
     */
    @PostConstruct
    public void ensureAdminUserExists() {
        String adminEmail = "admin@enviro-alert.com";

        if (userRepository.findByEmail(adminEmail) == null) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);

            userRepository.save(admin);
            System.out.println("Admin user initialized: Email='admin@example.com', Password='admin123'");
        } else {
            System.out.println("Admin user already exists. No changes made.");
        }
    }
}
