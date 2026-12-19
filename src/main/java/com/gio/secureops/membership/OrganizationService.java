package com.gio.secureops.membership;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationService {
    
    private OrganizationRepository organizationRepository;
    private OrganizationMapper organizationMapper;

    public OrganizationService(
        OrganizationRepository organizationRepository,
        OrganizationMapper organizationMapper
    ) {
        this.organizationRepository = organizationRepository;
        this.organizationMapper = organizationMapper;
    }

    @Transactional
    public OrganizationResponse create(CreateOrganizationRequest request) {
        String name = request.name().trim();

        if (organizationRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateOrganizationNameException(name);
        }

        Organization organization = new Organization(name);
        Organization savedOrganization = organizationRepository.save(organization);

        return organizationMapper.toResponse(savedOrganization);
    }
}
