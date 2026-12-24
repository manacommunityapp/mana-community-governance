package com.governance.application.service;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Sample records shown while a community has none of its own. Off unless both ids are configured,
 * so that a real community never sees invented office bearers, votes or minutes.
 */
@Component
public class DemoData {

    private final Long communityId;

    /** The platform user every sample person points to. */
    @Getter
    private final Long ownerUserId;

    public DemoData(@Value("${governance.demo-data.community-id:#{null}}") Long communityId,
                    @Value("${governance.demo-data.owner-user-id:#{null}}") Long ownerUserId) {
        this.communityId = communityId;
        this.ownerUserId = ownerUserId;
    }

    public boolean isFor(Long requestedCommunityId) {
        return communityId != null && ownerUserId != null && communityId.equals(requestedCommunityId);
    }
}
