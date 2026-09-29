package com.governance.domain.minutes.model;

import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "governance_minutes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernanceMinutes extends BaseEntity {

    @Column(nullable = false)
    private UUID meetingId;

    @Column(nullable = false)
    private String title; // "Official AGM 2026 Minutes"

    private LocalDate meetingDate;
    private Integer membersPresentCount;
    private boolean quorumAchieved;

    @Column(length = 8000, nullable = false)
    private String minutesBody; // Markdown / structured minutes text

    @Column(length = 2000)
    private String decisionsSummary;

    @Builder.Default
    private Integer versionNumber = 1;

    private String signedBySecretaryName;
    private String signedByPresidentName;
    private LocalDateTime signedAt;
    private String documentHash; // SHA-256 integrity hash

    @Builder.Default
    private boolean isPublished = false;

    private LocalDateTime publishedAt;
}
