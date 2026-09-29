package com.governance.domain.records.repository;

import com.governance.domain.records.model.GovernanceDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GovernanceDocumentRepository extends JpaRepository<GovernanceDocument, UUID> {
    List<GovernanceDocument> findByCommunityIdOrderByDocumentDateDesc(String communityId);
    List<GovernanceDocument> findByCommunityIdAndCategory(String communityId, GovernanceDocument.DocumentCategory category);
    List<GovernanceDocument> findByCommunityIdAndYear(String communityId, String year);
}
