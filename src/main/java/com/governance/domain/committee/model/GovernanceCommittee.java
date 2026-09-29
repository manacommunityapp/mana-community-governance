package com.governance.domain.committee.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "governance_committees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernanceCommittee extends BaseEntity {

    @Column(nullable = false)
    private String committeeName; // "Executive Management Committee 2026-2028", "Security Subcommittee"

    private LocalDate termStart;
    private LocalDate termEnd;

    @Builder.Default
    private boolean isActive = true;

    private String description;

    @OneToMany(mappedBy = "committee", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonManagedReference
    private List<CommitteeMember> members = new ArrayList<>();
}
