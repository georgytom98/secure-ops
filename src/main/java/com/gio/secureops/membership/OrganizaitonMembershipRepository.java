package com.gio.secureops.membership;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizaitonMembershipRepository extends JpaRepository<OrganizationMembership, Long> {
    
    boolean existsByUserIdAndOrganizationId(Long userId, Long organizationId);

    List<OrganizationMembership> findByOrganizationId(Long organizationId);

    List<OrganizationMembership> findByUserId(Long userId);
}
