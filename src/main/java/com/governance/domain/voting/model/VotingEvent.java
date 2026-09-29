package com.governance.domain.voting.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.governance.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "governance_voting_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotingEvent extends BaseEntity {

    @Column(nullable = false)
    private String title;

    private UUID proposalId;
    private UUID meetingId;
    private UUID electionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VotingType votingType; // YES_NO, YES_NO_ABSTAIN, SINGLE_CHOICE, MULTIPLE_CHOICE, ELECTION

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EligibilityModel eligibilityModel = EligibilityModel.ONE_VOTE_PER_FLAT; // ONE_VOTE_PER_FLAT, OWNER_ONLY, MEMBER_BASED

    private LocalDateTime opensAt;
    private LocalDateTime closesAt;

    @Builder.Default
    private boolean isSecretBallot = true;

    @Builder.Default
    private boolean allowChangeVote = false;

    private Integer totalEligibleVoters = 0;
    private Integer totalBallotsCast = 0;
    private Integer quorumRequiredCount = 0;

    @Builder.Default
    private boolean quorumAchieved = false;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private VotingStatus status = VotingStatus.UPCOMING; // UPCOMING, ACTIVE, CLOSED, RESULT_DECLARED

    private UUID winningOptionId;
    private String winningOptionLabel;

    @OneToMany(mappedBy = "votingEvent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    @JsonManagedReference
    private List<VotingOption> options = new ArrayList<>();

    public enum VotingType {
        YES_NO, YES_NO_ABSTAIN, SINGLE_CHOICE, MULTIPLE_CHOICE, ELECTION
    }

    public enum EligibilityModel {
        ONE_VOTE_PER_FLAT, OWNER_ONLY, MEMBER_BASED, CUSTOM
    }

    public enum VotingStatus {
        UPCOMING, ACTIVE, CLOSED, RESULT_DECLARED
    }
}
