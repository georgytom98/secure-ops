package com.gio.secureops.membership;

import org.springframework.stereotype.Component;

@Component
public class MembershipMapper {
    
    public MembershipResponse toResponse(OrganizationMembership membership) {
        User user = membership.getUser();
        Organization organization = membership.getOrganization();
        
        return new MembershipResponse(
            membership.getId(),
            
            user.getId(),
            user.getName(),
            user.getEmail(),

            organization.getId(),
            organization.getName(),

            membership.getRole(),
            membership.getStatus(),
            membership.getJoinedAt()
        );

    }
}