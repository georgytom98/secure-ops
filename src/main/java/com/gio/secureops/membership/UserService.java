package com.gio.secureops.membership;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    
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
            throw new DuplicateUserEmailException(email);
        }

        User user = new User(name, email);
        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }
}
