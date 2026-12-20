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
@RequestMapping("/api/organizations")
public class OrganizationController {
    
    private OrganizationService organizationService;
    private MembershipService membershipService;

    public OrganizationController(
        OrganizationService organizationService,
        MembershipService membershipService
    ) {
        this.organizationService = organizationService;
        this.membershipService = membershipService;
    }
    
    @GetMapping("/{organizationId}/memberships")
    public List<MembershipResponse> getMembershipsByOrganization(
        @PathVariable Long organizationId
    ) {
        List<MembershipResponse> response =
            membershipService.findMembershipByOrganization(organizationId);
        return response;
    }

    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(
        @Valid @RequestBody CreateOrganizationRequest request
    ) {
        OrganizationResponse response = organizationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{organizationId}/memberships")
    public ResponseEntity<MembershipResponse> addMembership(
        @PathVariable Long organizationId,
        @Valid @RequestBody AddMembershipRequest request
    ) {
        MembershipResponse response =
            membershipService.addMembership(organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
}
