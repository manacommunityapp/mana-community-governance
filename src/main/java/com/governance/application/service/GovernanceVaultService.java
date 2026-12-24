package com.governance.application.service;

import com.manacommunity.common.user.security.UserPrincipal;
import com.governance.domain.records.model.GovernanceDocument;
import com.governance.domain.records.repository.GovernanceDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GovernanceVaultService {

    private final GovernanceDocumentRepository documentRepository;
    private final DemoData demoData;

    @Transactional(readOnly = true)
    public List<GovernanceDocument> getAllDocuments(Long communityId) {
        List<GovernanceDocument> list = documentRepository.findByCommunityIdOrderByDocumentDateDesc(communityId);
        if (list.isEmpty() && demoData.isFor(communityId)) {
            return seedSampleDocuments(communityId);
        }
        return list;
    }

    @Transactional
    public GovernanceDocument uploadDocument(UserPrincipal uploader, Long communityId, GovernanceDocument doc) {
        doc.setCommunityId(communityId);
        doc.setUploadedByName(uploader.getUser() != null ? uploader.getUser().getFullName() : uploader.getUsername());
        if (doc.getDocumentHash() == null || doc.getDocumentHash().isBlank()) {
            doc.setDocumentHash("SHA256-" + UUID.randomUUID().toString().replace("-", ""));
        }
        return documentRepository.save(doc);
    }

    private List<GovernanceDocument> seedSampleDocuments(Long communityId) {
        GovernanceDocument d1 = GovernanceDocument.builder()
                .title("Annual Audited Financial Statement & P&L (FY 2025-26)")
                .category(GovernanceDocument.DocumentCategory.BUDGET_REPORT)
                .year("2026")
                .documentDate(LocalDate.now().minusMonths(2))
                .fileUrl("https://vault.mana.community/docs/financial-statement-2025-26.pdf")
                .fileSizeBytes("2.4 MB")
                .fileFormat("PDF")
                .documentHash("9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08")
                .versionNumber(1)
                .uploadedByName("Treasurer / Priya M.")
                .build();
        d1.setCommunityId(communityId);

        GovernanceDocument d2 = GovernanceDocument.builder()
                .title("Official Community Bye-Laws & Code of Conduct (Amended 2025)")
                .category(GovernanceDocument.DocumentCategory.BYE_LAW)
                .year("2025")
                .documentDate(LocalDate.now().minusMonths(8))
                .fileUrl("https://vault.mana.community/docs/bye-laws-2025.pdf")
                .fileSizeBytes("1.8 MB")
                .fileFormat("PDF")
                .documentHash("5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8")
                .versionNumber(2)
                .uploadedByName("Secretary / Rahul V.")
                .build();
        d2.setCommunityId(communityId);

        GovernanceDocument d3 = GovernanceDocument.builder()
                .title("Resolution RES-2026-0042: EV Charging Stations Project Charter")
                .category(GovernanceDocument.DocumentCategory.RESOLUTION)
                .year("2026")
                .documentDate(LocalDate.now().minusDays(10))
                .fileUrl("https://vault.mana.community/docs/resolution-res-2026-0042.pdf")
                .fileSizeBytes("640 KB")
                .fileFormat("PDF")
                .documentHash("4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a")
                .versionNumber(1)
                .uploadedByName("President / Sandeep K.")
                .build();
        d3.setCommunityId(communityId);

        return documentRepository.saveAll(List.of(d1, d2, d3));
    }
}
