package com.gio.secureops.membership;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipService {
    
    private OrganizaitonMembershipRepository membershipRepository;
    private UserRepository userRepository;
    private OrganizationRepository organizationRepository;
    private MembershipMapper membershipMapper;

    public MembershipService(
        OrganizaitonMembershipRepository membershipRepository,
        UserRepository userRepository,
        OrganizationRepository organizationRepository,
        MembershipMapper membershipMapper
    ) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.membershipMapper = membershipMapper;
    }

    @Transactional
    public MembershipResponse addMembership(Long organizationId, AddMembershipRequest request) {
        Organization organization = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new OrganizationNotFoundException(organizationId));

        User user = userRepository.findById(request.userId())
            .orElseThrow(() -> new UserNotFoundException(request.userId()));

        if (membershipRepository.existsByUserIdAndOrganizationId(request.userId(), organizationId)) {
            throw new DuplicateMembershipException(request.userId(), organizationId);
        }

        OrganizationMembership membership = 
            new OrganizationMembership(user, organization, request.role());

        OrganizationMembership savedMembership = membershipRepository.save(membership);

        return membershipMapper.toResponse(savedMembership);
    }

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

    @Transactional(readOnly = true)
    public List<MembershipResponse> findMembershipByOrganization(Long organizationId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new OrganizationNotFoundException(organizationId);
        }

        return membershipRepository.findByOrganizationId(organizationId)
            .stream()
            .map(membershipMapper::toResponse)
            .toList();
    }

    @Transactional
    public MembershipResponse updateRole(Long membershipId, UpdateMembershipRoleRequest request) {
        OrganizationMembership membership = membershipRepository.findById(membershipId)
            .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        
        membership.changeRole(request.role());

        return membershipMapper.toResponse(membership);
    }

    @Transactional
    public MembershipResponse updateStatus(Long membershipId, UpdateMembershipStatusRequest request) {
        OrganizationMembership membership = membershipRepository.findById(membershipId)
            .orElseThrow(() -> new MembershipNotFoundException(membershipId));
        
        membership.changeStatus(request.status());

        return membershipMapper.toResponse(membership);
    }

    @Transactional
    public void removeMembership(Long membershipId) {
        OrganizationMembership membership = membershipRepository.findById(membershipId)
            .orElseThrow(() -> new MembershipNotFoundException(membershipId));

        membershipRepository.delete(membership);
    }
}
