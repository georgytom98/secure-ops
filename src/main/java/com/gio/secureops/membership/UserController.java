package com.gio.secureops.membership;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private UserService userService;
    private MembershipService membershipService;

    public UserController(
        UserService userService,
        MembershipService membershipService
    ) {
        this.userService = userService;
        this.membershipService = membershipService;
    }

    @PostMapping
    ResponseEntity<UserResponse> createUser(
        @Valid @RequestBody CreateUserRequest request
    ) {
        UserResponse response = userService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}/memberships")
    public List<MembershipResponse> getMembershipsByUser(
        @PathVariable Long userId
    ) {
        List<MembershipResponse> response =
            membershipService.findMembershipByUsers(userId);
        return response;
    }
}
