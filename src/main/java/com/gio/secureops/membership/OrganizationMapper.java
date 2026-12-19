package com.gio.secureops.membership;

import org.springframework.stereotype.Component;

@Component
public class OrganizationMapper {
    
    public OrganizationResponse toResponse(Organization organization) {
        return new OrganizationResponse(
            organization.getId(),
            organization.getName(),
            organization.getCreatedAt()
        );
    }
}
