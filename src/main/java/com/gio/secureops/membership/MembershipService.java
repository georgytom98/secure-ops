package com.gio.secureops.membership;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gio.secureops.config.CacheNames;

@Service
public class MembershipService {

    private static final Logger log =
        LoggerFactory.getLogger(MembershipService.class);
    
    private OrganizaitonMembershipRepository membershipRepository;
    private UserRepository userRepository;
    private OrganizationRepository organizationRepository;
    private MembershipMapper membershipMapper;
    private MembershipCacheService membershipCacheService;

    public MembershipService(
        OrganizaitonMembershipRepository membershipRepository,
        UserRepository userRepository,
        OrganizationRepository organizationRepository,
        MembershipMapper membershipMapper,
        MembershipCacheService membershipCacheService
    ) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.membershipMapper = membershipMapper;
        this.membershipCacheService = membershipCacheService;
    }

    @Transactional
    public MembershipResponse addMembership(Long organizationId, AddMembershipRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new OrganizationNotFoundException(organizationId));

        User user = userRepository.findById(request.userId())
            .orElseThrow(() -> new UserNotFoundException(request.userId()));

        if (membershipRepository.existsByUserIdAndOrganizationId(request.userId(), organizationId)) {
            log.warn("Membership creation rejected because membership already exists:userId={}, organizationId={}",
                user.getId(),
                organization.getId()
            );
            throw new DuplicateMembershipException(request.userId(), organizationId);
        }

        OrganizationMembership membership = 
            new OrganizationMembership(user, organization, request.role());

        OrganizationMembership savedMembership = membershipRepository.save(membership);

        membershipCacheService.evictMembershipCaches(organization.getId(), user.getId());
        
        log.info("Membership added: membershipId={}, userId={}, organizationId={}, role={}",
            savedMembership.getId(),
            user.getId(),
            organization.getId(),
            savedMembership.getRole()
        );

        return membershipMapper.toResponse(savedMembership);
    }

    @Cacheable(
        cacheNames = CacheNames.MEMBERSHIPS_BY_USER,
        key = "#userId"
    )
    @Transactional(readOnly = true)
    public List<MembershipResponse> findMembershipByUsers(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }

        return membershipRepository.findByUserIdWithUserAndOrganization(userId)
            .stream()
            .map(membershipMapper::toResponse)
            .toList();                
    }
    
    @Cacheable(
        cacheNames = CacheNames.MEMBERSHIPS_BY_ORGANIZATION,
        key = "#organizationId"
    )
    @Transactional(readOnly = true)
    public List<MembershipResponse> findMembershipByOrganization(Long organizationId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new OrganizationNotFoundException(organizationId);
        }

        return membershipRepository.findMembershipResponsesByOrganizationId(organizationId);
    }

    @Transactional
    public MembershipResponse updateRole(Long membershipId, UpdateMembershipRoleRequest request) {
        OrganizationMembership membership = membershipRepository.findById(membershipId)
            .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        
        Long userId = membership.getUser().getId();
        Long organizationId = membership.getOrganization().getId();

        MembershipRole oldRole = membership.getRole();
        membership.changeRole(request.role());

        membershipCacheService.evictMembershipCaches(organizationId, userId);

        log.info("Membership role changed: membershipId={}, oldRole={}, newRole={}",
            oldRole,
            membership.getRole()
        );
        return membershipMapper.toResponse(membership);
    }

    @Transactional
    public MembershipResponse updateStatus(Long membershipId, UpdateMembershipStatusRequest request) {
        OrganizationMembership membership = membershipRepository.findById(membershipId)
            .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        
        Long userId = membership.getUser().getId();
        Long organizationId = membership.getOrganization().getId();

        MembershipStatus oldStatus = membership.getStatus();
        membership.changeStatus(request.status());

        membershipCacheService.evictMembershipCaches(organizationId, userId);

        log.info("Membership status changes: membershipId={}, oldStatus={}, newStatus={}",
            oldStatus,
            membership.getStatus()
        );
        return membershipMapper.toResponse(membership);
    }

    @Transactional
    public void removeMembership(Long membershipId) {
        OrganizationMembership membership = membershipRepository.findById(membershipId)
            .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        Long userId = membership.getUser().getId();
        Long organizationId = membership.getOrganization().getId();

        membershipCacheService.evictMembershipCaches(organizationId, userId);
        
        log.info("Membership removed: membershipId={}, userId={}, organizationId={}",
            membership.getId(),
            membership.getUser().getId(),
            membership.getOrganization().getId()
        );
        membershipRepository.delete(membership);
    }
}
