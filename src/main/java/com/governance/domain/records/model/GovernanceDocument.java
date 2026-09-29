package com.governance.domain.records.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "governance_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernanceDocument extends BaseEntity {

    @Column(nullable = false)
    private String title; // "Annual Budget Statement 2026-2027", "AGM 2025 Official Minutes"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentCategory category; // MINUTES, RESOLUTION, POLICY_RULE, BUDGET_REPORT, NOTICE, BYE_LAW, ELECTION_RECORD

    private String year; // "2026", "2025"
    private LocalDate documentDate;
    private String fileUrl;
    private String fileSizeBytes;
    private String fileFormat; // "PDF", "DOCX"

    @Column(nullable = false)
    private String documentHash; // SHA-256 integrity hash

    private Integer versionNumber;
    private String uploadedByName;

    @Builder.Default
    private boolean isOfficialVaultRecord = true;

    public enum DocumentCategory {
        MINUTES,
        RESOLUTION,
        POLICY_RULE,
        BUDGET_REPORT,
        NOTICE,
        BYE_LAW,
        ELECTION_RECORD
    }
}
