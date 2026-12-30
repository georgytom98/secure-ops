package com.gio.secureops.dev;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gio.secureops.membership.User;
import com.gio.secureops.membership.UserRepository;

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

        String email = "dev.user@example.com";
        String password = "password123";

        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseGet(() ->
                new User(
                    "Dev User",
                    email)
            );
        
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            user.changePasswordHash(passwordEncoder.encode(password));
            userRepository.save(user);
            log.info("Dev security user password initialized: email={}", email);
        } else {
            log.info("Dev security user already has password configured: email={}", email);
        }
    }
}
