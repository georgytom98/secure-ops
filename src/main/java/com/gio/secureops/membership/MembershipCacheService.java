package com.gio.secureops.membership;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.gio.secureops.config.CacheNames;

@Service
public class MembershipCacheService {
    
    private static final Logger log =
        LoggerFactory.getLogger(MembershipCacheService.class);

    @Caching(
        evict = {
            @CacheEvict(
                cacheNames = CacheNames.MEMBERSHIPS_BY_ORGANIZATION,
                key = "#organizationId"
            ),
            @CacheEvict(
                cacheNames = CacheNames.MEMBERSHIPS_BY_USER,
                key = "#userId"
            )
        }
    )
    public void evictMembershipCaches(Long organizationId, Long userId) {
        log.info("Membership caches evicted: organizationId={}, userId={}",
            organizationId,
            userId
        );
    }
}
