package com.governance.domain.records.repository;

import com.governance.domain.records.model.GovernanceDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GovernanceDocumentRepository extends JpaRepository<GovernanceDocument, UUID> {
    List<GovernanceDocument> findByCommunityIdOrderByDocumentDateDesc(Long communityId);
    List<GovernanceDocument> findByCommunityIdAndCategory(Long communityId, GovernanceDocument.DocumentCategory category);
    List<GovernanceDocument> findByCommunityIdAndYear(Long communityId, String year);
}
