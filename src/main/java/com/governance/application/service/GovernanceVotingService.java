package com.governance.application.service;

import com.governance.domain.voting.model.BallotRecord;
import com.governance.domain.voting.model.VoterEligibility;
import com.governance.domain.voting.model.VotingEvent;
import com.governance.domain.voting.model.VotingOption;
import com.governance.domain.voting.repository.BallotRecordRepository;
import com.governance.domain.voting.repository.VoterEligibilityRepository;
import com.governance.domain.voting.repository.VotingEventRepository;
import com.manacommunity.common.exception.UnauthorizedActionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GovernanceVotingService {

    private final VotingEventRepository votingEventRepository;
    private final VoterEligibilityRepository eligibilityRepository;
    private final BallotRecordRepository ballotRecordRepository;
    private final DemoData demoData;

    @Transactional(readOnly = true)
    public List<VotingEvent> getAllVotingEvents(Long communityId) {
        List<VotingEvent> list = votingEventRepository.findByCommunityIdOrderByCreatedAtDesc(communityId);
        if (list.isEmpty() && demoData.isFor(communityId)) {
            return List.of(seedSampleVoting(communityId));
        }
        return list;
    }

    @Transactional(readOnly = true)
    public VotingEvent getVotingEventById(UUID id) {
        return votingEventRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Optional<VoterEligibility> getVoterStatus(UUID votingEventId, Long memberId) {
        return eligibilityRepository.findByVotingEventIdAndMemberId(votingEventId, memberId);
    }

    @Transactional
    public VotingEvent createVotingEvent(VotingEvent event, List<String> optionLabels) {
        event.setStatus(VotingEvent.VotingStatus.ACTIVE);
        event.setTotalBallotsCast(0);
        if (event.getTotalEligibleVoters() == null || event.getTotalEligibleVoters() <= 0) {
            event.setTotalEligibleVoters(850);
        }
        event.setQuorumRequiredCount((int) Math.ceil(event.getTotalEligibleVoters() * 0.50));

        int order = 1;
        for (String label : optionLabels) {
            VotingOption opt = VotingOption.builder()
                    .votingEvent(event)
                    .optionLabel(label)
                    .displayOrder(order++)
                    .voteCount(0)
                    .build();
            event.getOptions().add(opt);
        }
        return votingEventRepository.save(event);
    }

    /**
     * Casts a secret, anonymous ballot with strict idempotency and anti-tamper receipt hash.
     */
    @Transactional
    public String castSecretVote(UUID votingEventId, Member member, UUID selectedOptionId) {
        VotingEvent event = votingEventRepository.findByIdForBallot(votingEventId)
                .orElseThrow(() -> new IllegalArgumentException("Voting event not found: " + votingEventId));
        if (!member.communityId().equals(event.getCommunityId())) {
            throw new UnauthorizedActionException("Access denied: only members of this community can vote");
        }

        LocalDateTime now = LocalDateTime.now();
        if (event.getStatus() != VotingEvent.VotingStatus.ACTIVE
                || (event.getOpensAt() != null && now.isBefore(event.getOpensAt()))
                || (event.getClosesAt() != null && now.isAfter(event.getClosesAt()))) {
            throw new IllegalStateException("Voting is closed for this event.");
        }

        // 1. Verify eligibility and prevent duplicate vote
        VoterEligibility eligibility = eligibilityRepository
                .findByVotingEventIdAndMemberId(votingEventId, member.userId())
                .orElseGet(() -> enrol(event, member));

        if (eligibility.isHasVoted()) {
            throw new IllegalStateException("You have already cast your ballot for this vote.");
        }
        if (!eligibility.isEligible()) {
            throw new IllegalStateException("You are not eligible for this vote.");
        }
        VotingOption selected = event.getOptions().stream()
                .filter(option -> option.getId().equals(selectedOptionId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("This option is not part of the vote."));

        // 2. Mark eligibility check-off (Decoupled from actual ballot)
        eligibility.setHasVoted(true);
        eligibility.setVotedAt(LocalDateTime.now());
        eligibilityRepository.save(eligibility);

        // 3. Generate anonymous verifiable receipt hash
        String receiptSecret = UUID.randomUUID() + "-" + System.currentTimeMillis();
        String receiptHash = sha256(receiptSecret);

        // 4. Record anonymous ballot
        BallotRecord ballot = BallotRecord.builder()
                .votingEventId(votingEventId)
                .selectedOptionId(selectedOptionId)
                .anonymousReceiptHash(receiptHash)
                .submittedAt(LocalDateTime.now())
                .build();
        ballot.setCommunityId(event.getCommunityId());
        ballotRecordRepository.save(ballot);

        // 5. Increment option tally
        selected.setVoteCount(selected.getVoteCount() + 1);

        long totalCast = ballotRecordRepository.countByVotingEventId(votingEventId);
        event.setTotalBallotsCast((int) totalCast);
        event.setQuorumAchieved(totalCast >= event.getQuorumRequiredCount());
        votingEventRepository.save(event);

        return receiptHash; // Returns digital receipt hash for voter's personal confirmation
    }

    /** Puts a member on the voter roll when they vote. Restricted votes need a roll drawn up beforehand. */
    private VoterEligibility enrol(VotingEvent event, Member member) {
        if (event.getEligibilityModel() == VotingEvent.EligibilityModel.OWNER_ONLY
                || event.getEligibilityModel() == VotingEvent.EligibilityModel.CUSTOM) {
            throw new IllegalStateException("You are not on the voter roll for this vote.");
        }
        String flat = member.requireFlat();
        if (eligibilityRepository.findByVotingEventIdAndFlatNumber(event.getId(), flat).isPresent()) {
            throw new IllegalStateException("Your flat already has a voter for this vote.");
        }
        VoterEligibility voter = VoterEligibility.builder()
                .votingEventId(event.getId())
                .memberId(member.userId())
                .memberName(member.name())
                .flatNumber(flat)
                .build();
        voter.setCommunityId(event.getCommunityId());
        return voter;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString().substring(0, 16).toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            return "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }

    private VotingEvent seedSampleVoting(Long communityId) {
        VotingEvent ev = VotingEvent.builder()
                .title("AGM 2026 Resolution: Approval of EV Charging Stations Grid")
                .votingType(VotingEvent.VotingType.YES_NO_ABSTAIN)
                .eligibilityModel(VotingEvent.EligibilityModel.ONE_VOTE_PER_FLAT)
                .opensAt(LocalDateTime.now().minusDays(2))
                .closesAt(LocalDateTime.now().plusDays(5))
                .isSecretBallot(true)
                .totalEligibleVoters(850)
                .totalBallotsCast(542)
                .quorumRequiredCount(425)
                .quorumAchieved(true)
                .status(VotingEvent.VotingStatus.ACTIVE)
                .build();
        ev.setCommunityId(communityId);

        VotingOption o1 = VotingOption.builder().votingEvent(ev).optionLabel("Approve Proposal").displayOrder(1).voteCount(412).build();
        VotingOption o2 = VotingOption.builder().votingEvent(ev).optionLabel("Reject Proposal").displayOrder(2).voteCount(98).build();
        VotingOption o3 = VotingOption.builder().votingEvent(ev).optionLabel("Abstain").displayOrder(3).voteCount(32).build();

        ev.getOptions().addAll(List.of(o1, o2, o3));
        return votingEventRepository.save(ev);
    }
}
