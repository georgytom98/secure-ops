package com.gio.secureops.dev;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gio.secureops.membership.User;
import com.gio.secureops.membership.UserRepository;
import com.gio.secureops.security.SecurityRole;

@Profile("dev")
@Component
public class DevSecurityUserSeeder implements CommandLineRunner {
    
    private static Logger log = 
        LoggerFactory.getLogger(DevSecurityUserSeeder.class);

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public DevSecurityUserSeeder(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        createUserIfNeeded(
            "Dev User",
            "dev.user@example.com",
            "password123",
            SecurityRole.USER
        );

        createUserIfNeeded(
            "Dev Admin",
            "dev.admin@example.com",
            "password123",
            SecurityRole.ADMIN
        );
    }

    private void createUserIfNeeded(
        String name,
        String email,
        String password,
        SecurityRole role
    ) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseGet(() -> new User(name, email));

        boolean changed = false;

        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            user.changePasswordHash(passwordEncoder.encode(password));
            changed = true;
        }
        if (user.getSecurityRole() != role) {
            user.changeSecurityRole(role);
            changed = true;
        }

        if (changed) {
            userRepository.save(user);
            log.info("Dev security user initialized: email={}, role={}", email, role);
        } else {
            log.info("Dev security user already initialized: email={}, role={}", email, role);
        }
    }
    
}
