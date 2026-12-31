package com.gio.secureops.membership;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gio.secureops.config.OpenApiConfig;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
    name = "Memberships",
    description = "User, organization, and membership management endpoints."
)
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
@RestController
@RequestMapping("/api/memberships")
public class MembershipController {
    
    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PatchMapping("/{membershipId}/role")
    public MembershipResponse updateRole(
        @PathVariable Long membershipId,
        @Valid @RequestBody UpdateMembershipRoleRequest request
    ) {
        return membershipService.updateRole(membershipId, request);
    }

    @PatchMapping("/{membershipId}/status")
    public MembershipResponse updateStatus(
        @PathVariable Long membershipId,
        @Valid @RequestBody UpdateMembershipStatusRequest request
    ) {
        return membershipService.updateStatus(membershipId, request);
    }

    @DeleteMapping("/{membershipId}")
    public ResponseEntity<Void> removeMembership(@PathVariable Long membershipId) {
        membershipService.removeMembership(membershipId);
        return ResponseEntity.noContent().build();
    }
}
