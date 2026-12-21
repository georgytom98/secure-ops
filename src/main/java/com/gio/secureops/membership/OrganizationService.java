package com.gio.secureops.membership;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationService {
    
    private static final Logger log =
        LoggerFactory.getLogger(OrganizationService.class);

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
            log.warn("Organization creation rejected due to duplicate name: name={}", name);
            throw new DuplicateOrganizationNameException(name);
        }

        Organization organization = new Organization(name);
        Organization savedOrganization = organizationRepository.save(organization);

        log.info("Organization created: organizationId={}, name={}",
            savedOrganization.getId(),
            savedOrganization.getName()
        );
        return organizationMapper.toResponse(savedOrganization);
    }
}
