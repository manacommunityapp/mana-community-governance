package com.governance.application.service;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;

/** The signed-in person taking part in their community's governance, as stated by their token. */
public record Member(Long userId, Long communityId, String name, String flatNumber) {

    public static Member of(UserPrincipal principal) {
        Long userId = TenantAccessGuard.userId(principal);
        Long communityId = TenantAccessGuard.ownCommunityId(principal);
        String name = principal.getUser() != null ? principal.getUser().getFullName() : null;
        String flat = principal.getUser() != null ? principal.getUser().getFlatNo() : null;
        return new Member(userId, communityId, name == null || name.isBlank() ? "Member " + userId : name, flat);
    }

    /** Ballots count once per flat, so a member without one on their profile cannot vote. */
    public String requireFlat() {
        if (flatNumber == null || flatNumber.isBlank()) {
            throw new IllegalStateException("Your profile has no flat number, which is needed to vote.");
        }
        return flatNumber;
    }
}
