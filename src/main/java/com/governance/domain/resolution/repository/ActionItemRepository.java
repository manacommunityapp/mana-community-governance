package com.governance.domain.resolution.repository;

import com.governance.domain.resolution.model.ResolutionActionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActionItemRepository extends JpaRepository<ResolutionActionItem, UUID> {
    List<ResolutionActionItem> findByResolutionId(UUID resolutionId);
    List<ResolutionActionItem> findByCommunityIdAndStatus(String communityId, ResolutionActionItem.ActionItemStatus status);
}
