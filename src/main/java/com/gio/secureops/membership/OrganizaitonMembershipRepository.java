package com.gio.secureops.membership;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizaitonMembershipRepository extends JpaRepository<OrganizationMembership, Long> {
    
    boolean existsByUserIdAndOrganizationId(Long userId, Long organizationId);
    
    @EntityGraph(attributePaths = {"user", "organization"})
    List<OrganizationMembership> findByOrganizationId(Long organizationId);

    @Query(
        """
        select m from OrganizationMembership m
        join fetch m.user
        join fetch m.organization
        where m.organization.id = :organizationId
        """)
    List<OrganizationMembership> findByOrganizationIdWithUserAndOrganization(
        @Param("organizationId") Long organizationId
    );

    @Query(
        """
        select m from OrganizationMembership m
        join fetch m.user
        join fetch m.organization
        where m.user.id = :userId
        """)
    List<OrganizationMembership> findByUserIdWithUserAndOrganization(
        @Param("userId") Long userId
    );
    
}
