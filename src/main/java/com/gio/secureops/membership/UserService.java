package com.gio.secureops.membership;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    
    private static final Logger log =
        LoggerFactory.getLogger(UserService.class);

    private UserRepository userRepository;
    private UserMapper userMapper;

    public UserService(
        UserRepository userRepository,
        UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String name = request.name().trim();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(name)) {
            log.warn("User creation rejected due to duplicate email: email");
            throw new DuplicateUserEmailException(email);
        }

        User user = new User(name, email);
        User savedUser = userRepository.save(user);

        log.info("User created: userId={}, email={}",
            savedUser.getId(),
            savedUser.getEmail()
        );

        return userMapper.toResponse(savedUser);
    }
}
