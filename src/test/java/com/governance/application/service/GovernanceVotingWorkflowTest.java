package com.governance.application.service;

import com.governance.domain.voting.model.BallotRecord;
import com.governance.domain.voting.model.VoterEligibility;
import com.governance.domain.voting.model.VotingEvent;
import com.governance.domain.voting.model.VotingOption;
import com.governance.domain.voting.repository.BallotRecordRepository;
import com.governance.domain.voting.repository.VoterEligibilityRepository;
import com.governance.domain.voting.repository.VotingEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GovernanceVotingWorkflowTest {

    private static final Long COMMUNITY = 101L;
    private static final Member MEMBER = new Member(5L, COMMUNITY, "Asha Rao", "A-101");

    @Mock
    private VotingEventRepository votingEventRepository;

    @Mock
    private VoterEligibilityRepository eligibilityRepository;

    @Mock
    private BallotRecordRepository ballotRecordRepository;

    private GovernanceVotingService votingService;

    @BeforeEach
    void setUp() {
        votingService = new GovernanceVotingService(
                votingEventRepository,
                eligibilityRepository,
                ballotRecordRepository,
                new DemoData(null, null)
        );
    }

    @Test
    void testCreateVotingEventInitializesOptions() {
        VotingEvent event = VotingEvent.builder()
                .title("Approve Annual Landscaping Budget")
                .options(new ArrayList<>())
                .totalEligibleVoters(100)
                .build();
        event.setCommunityId(COMMUNITY);

        when(votingEventRepository.save(any(VotingEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        VotingEvent created = votingService.createVotingEvent(event, List.of("Yes", "No", "Abstain"));

        assertNotNull(created);
        assertEquals(VotingEvent.VotingStatus.ACTIVE, created.getStatus());
        assertEquals(3, created.getOptions().size());
        assertEquals("Yes", created.getOptions().get(0).getOptionLabel());
        assertEquals(0, created.getOptions().get(0).getVoteCount());
        assertEquals(50, created.getQuorumRequiredCount());
    }

    @Test
    void testCastSecretVoteSuccess() {
        UUID eventId = UUID.randomUUID();
        Long memberId = MEMBER.userId();
        UUID optionYesId = UUID.randomUUID();

        VotingOption yesOption = VotingOption.builder()
                .optionLabel("Yes")
                .voteCount(5)
                .build();
        yesOption.setId(optionYesId);

        List<VotingOption> options = new ArrayList<>();
        options.add(yesOption);

        VotingEvent event = VotingEvent.builder()
                .title("Special Assessment Vote")
                .status(VotingEvent.VotingStatus.ACTIVE)
                .quorumRequiredCount(10)
                .options(options)
                .build();
        event.setId(eventId);
        event.setCommunityId(COMMUNITY);

        when(votingEventRepository.findByIdForBallot(eventId)).thenReturn(Optional.of(event));

        VoterEligibility eligibility = VoterEligibility.builder()
                .votingEventId(eventId)
                .memberId(memberId)
                .flatNumber("A-101")
                .hasVoted(false)
                .isEligible(true)
                .build();

        when(eligibilityRepository.findByVotingEventIdAndMemberId(eventId, memberId))
                .thenReturn(Optional.of(eligibility));

        when(ballotRecordRepository.countByVotingEventId(eventId)).thenReturn(10L);

        String receipt = votingService.castSecretVote(eventId, MEMBER, optionYesId);

        assertNotNull(receipt);
        assertEquals(16, receipt.length()); // SHA-256 truncated to 16 hex characters for voter receipt

        assertTrue(eligibility.isHasVoted());
        assertNotNull(eligibility.getVotedAt());
        verify(eligibilityRepository, times(1)).save(eligibility);

        ArgumentCaptor<BallotRecord> ballotCaptor = ArgumentCaptor.forClass(BallotRecord.class);
        verify(ballotRecordRepository, times(1)).save(ballotCaptor.capture());
        assertEquals(optionYesId, ballotCaptor.getValue().getSelectedOptionId());
        assertEquals(receipt, ballotCaptor.getValue().getAnonymousReceiptHash());

        assertEquals(6, yesOption.getVoteCount());
        assertTrue(event.isQuorumAchieved());
    }

    @Test
    void testCastVoteDuplicateBlocked() {
        UUID eventId = UUID.randomUUID();
        Long memberId = MEMBER.userId();
        UUID optionId = UUID.randomUUID();

        VotingEvent event = VotingEvent.builder()
                .status(VotingEvent.VotingStatus.ACTIVE)
                .build();
        event.setId(eventId);
        event.setCommunityId(COMMUNITY);

        when(votingEventRepository.findByIdForBallot(eventId)).thenReturn(Optional.of(event));

        VoterEligibility alreadyVoted = VoterEligibility.builder()
                .votingEventId(eventId)
                .memberId(memberId)
                .hasVoted(true)
                .build();

        when(eligibilityRepository.findByVotingEventIdAndMemberId(eventId, memberId))
                .thenReturn(Optional.of(alreadyVoted));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                votingService.castSecretVote(eventId, MEMBER, optionId));

        assertTrue(ex.getMessage().contains("already cast your ballot"));
        verify(ballotRecordRepository, never()).save(any());
    }

    @Test
    void testCastVoteClosedEventBlocked() {
        UUID eventId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();

        VotingEvent closedEvent = VotingEvent.builder()
                .status(VotingEvent.VotingStatus.CLOSED)
                .build();
        closedEvent.setId(eventId);
        closedEvent.setCommunityId(COMMUNITY);

        when(votingEventRepository.findByIdForBallot(eventId)).thenReturn(Optional.of(closedEvent));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                votingService.castSecretVote(eventId, MEMBER, optionId));

        assertTrue(ex.getMessage().contains("Voting is closed"));
        verify(ballotRecordRepository, never()).save(any());
    }
}
