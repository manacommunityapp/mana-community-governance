package com.governance.application.service;

import com.governance.domain.committee.model.CommitteeMember;
import com.governance.domain.committee.model.GovernanceCommittee;
import com.governance.domain.committee.repository.CommitteeRepository;
import com.governance.domain.election.model.ElectionBallotCheckoff;
import com.governance.domain.election.model.ElectionCandidate;
import com.governance.domain.election.model.ElectionPosition;
import com.governance.domain.election.model.GovernanceElection;
import com.governance.domain.election.repository.CandidateRepository;
import com.governance.domain.election.repository.ElectionBallotCheckoffRepository;
import com.governance.domain.election.repository.ElectionPositionRepository;
import com.governance.domain.election.repository.ElectionRepository;
import com.manacommunity.common.exception.UnauthorizedActionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GovernanceCommitteeService {

    private final CommitteeRepository committeeRepository;
    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final ElectionPositionRepository positionRepository;
    private final ElectionBallotCheckoffRepository checkoffRepository;
    private final DemoData demoData;

    @Transactional(readOnly = true)
    public GovernanceCommittee getActiveCommittee(Long communityId) {
        return committeeRepository.findByCommunityIdAndIsActiveTrue(communityId)
                .orElseGet(() -> demoData.isFor(communityId) ? seedSampleCommittee(communityId) : null);
    }

    @Transactional(readOnly = true)
    public List<GovernanceElection> getAllElections(Long communityId) {
        List<GovernanceElection> list = electionRepository.findByCommunityIdOrderByCreatedAtDesc(communityId);
        if (list.isEmpty() && demoData.isFor(communityId)) {
            return List.of(seedSampleElection(communityId));
        }
        return list;
    }

    /** Members nominate themselves; the ballot shows the name and flat of their account. */
    @Transactional
    public ElectionCandidate nominateCandidate(UUID positionId, Member member, ElectionCandidate request) {
        ElectionPosition position = positionRepository.findById(positionId)
                .orElseThrow(() -> new IllegalArgumentException("Election position not found: " + positionId));
        assertMemberOf(member, position.getCommunityId());
        if (position.getElection().getStatus() != GovernanceElection.ElectionStatus.NOMINATION_OPEN) {
            throw new IllegalStateException("Nominations are not open for this election.");
        }
        if (candidateRepository.existsByPositionIdAndMemberId(positionId, member.userId())) {
            throw new IllegalStateException("You are already nominated for this position.");
        }
        ElectionCandidate candidate = ElectionCandidate.builder()
                .position(position)
                .memberId(member.userId())
                .candidateName(member.name())
                .flatNumber(member.flatNumber())
                .profession(request.getProfession())
                .residentSinceYear(request.getResidentSinceYear())
                .candidateStatement(request.getCandidateStatement())
                .manifestoDocUrl(request.getManifestoDocUrl())
                .build();
        return candidateRepository.save(candidate);
    }

    /** One vote per flat for each position. What is recorded is that the flat voted, not for whom. */
    @Transactional
    public ElectionCandidate castCandidateVote(UUID candidateId, Member member) {
        ElectionCandidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found: " + candidateId));
        ElectionPosition position = candidate.getPosition();
        assertMemberOf(member, position.getCommunityId());
        if (position.getElection().getStatus() != GovernanceElection.ElectionStatus.VOTING_ACTIVE) {
            throw new IllegalStateException("Voting is not open for this election.");
        }
        if (candidate.getStatus() != ElectionCandidate.CandidateStatus.APPROVED) {
            throw new IllegalStateException("This candidate is not on the ballot.");
        }
        String flat = member.requireFlat();
        if (checkoffRepository.hasVoted(position.getId(), member.userId(), flat)) {
            throw new IllegalStateException("Your flat has already voted for this position.");
        }
        ElectionBallotCheckoff checkoff = ElectionBallotCheckoff.builder()
                .positionId(position.getId())
                .memberId(member.userId())
                .flatNumber(flat)
                .build();
        checkoff.setCommunityId(position.getCommunityId());
        checkoffRepository.save(checkoff);
        candidateRepository.addVote(candidateId);
        return candidateRepository.findById(candidateId).orElseThrow();
    }

    private static void assertMemberOf(Member member, Long communityId) {
        if (!member.communityId().equals(communityId)) {
            throw new UnauthorizedActionException("Access denied: only members of this community can do this");
        }
    }

    private GovernanceCommittee seedSampleCommittee(Long communityId) {
        GovernanceCommittee comm = GovernanceCommittee.builder()
                .committeeName("Management Committee 2024-2026")
                .termStart(LocalDate.now().minusYears(2))
                .termEnd(LocalDate.now().plusMonths(2))
                .isActive(true)
                .description("Elected resident executive committee responsible for community administration, maintenance oversight, and legal compliance.")
                .build();
        comm.setCommunityId(communityId);

        CommitteeMember m1 = CommitteeMember.builder().committee(comm).memberId(demoData.getOwnerUserId()).memberName("Sandeep Kumar").flatNumber("B-402").roleTitle("President").responsibilityDomain("Governance, Legal & External Liaison").build();
        CommitteeMember m2 = CommitteeMember.builder().committee(comm).memberId(demoData.getOwnerUserId()).memberName("Rahul Verma").flatNumber("A-201").roleTitle("Secretary").responsibilityDomain("Operations, Helpdesk & Communications").build();
        CommitteeMember m3 = CommitteeMember.builder().committee(comm).memberId(demoData.getOwnerUserId()).memberName("Priya Menon").flatNumber("C-503").roleTitle("Treasurer").responsibilityDomain("Finance, Audits & Sinking Fund").build();
        CommitteeMember m4 = CommitteeMember.builder().committee(comm).memberId(demoData.getOwnerUserId()).memberName("Arjun Mehta").flatNumber("Villa 12").roleTitle("Joint Secretary").responsibilityDomain("Security, CCTV & Infrastructure").build();
        CommitteeMember m5 = CommitteeMember.builder().committee(comm).memberId(demoData.getOwnerUserId()).memberName("Kavita Rao").flatNumber("B-104").roleTitle("Committee Member").responsibilityDomain("Sports, Clubhouse & Cultural Events").build();

        comm.getMembers().addAll(List.of(m1, m2, m3, m4, m5));
        return committeeRepository.save(comm);
    }

    private GovernanceElection seedSampleElection(Long communityId) {
        GovernanceElection el = GovernanceElection.builder()
                .title("Management Committee Biennial Elections 2026-2028")
                .nominationStartDate(LocalDate.now().plusDays(10))
                .nominationEndDate(LocalDate.now().plusDays(20))
                .verificationDate(LocalDate.now().plusDays(22))
                .votingStartDate(LocalDate.now().plusDays(25))
                .votingEndDate(LocalDate.now().plusDays(26))
                .status(GovernanceElection.ElectionStatus.NOMINATION_OPEN)
                .returningOfficerName("Adv. Mohan Deshmukh (Independent Returning Officer)")
                .rulesSummary("One eligible vote per registered flat unit. Secret electronic ballot authenticated via verified community credentials.")
                .build();
        el.setCommunityId(communityId);

        ElectionPosition p1 = ElectionPosition.builder().election(el).positionTitle("President (1 Seat)").seatsAvailable(1).eligibilityCriteria("Resident Owner > 2 years").build();
        ElectionPosition p2 = ElectionPosition.builder().election(el).positionTitle("Secretary (1 Seat)").seatsAvailable(1).eligibilityCriteria("Resident Owner > 1 year").build();
        ElectionPosition p3 = ElectionPosition.builder().election(el).positionTitle("Treasurer (1 Seat)").seatsAvailable(1).eligibilityCriteria("Finance / CA / MBA background preferred").build();

        ElectionCandidate c1 = ElectionCandidate.builder().position(p1).memberId(demoData.getOwnerUserId()).candidateName("Sandeep Kumar").flatNumber("B-402").profession("Software Architect").residentSinceYear("2021").candidateStatement("Focused on 100% digital governance transparency, solar energy integration, and upgrading community sports infrastructure.").status(ElectionCandidate.CandidateStatus.APPROVED).votesReceived(214).build();
        ElectionCandidate c2 = ElectionCandidate.builder().position(p1).memberId(demoData.getOwnerUserId()).candidateName("Kishore V.").flatNumber("A-804").profession("Consultant").residentSinceYear("2020").candidateStatement("Committed to lowering maintenance charges and strict vendor audit benchmarks.").status(ElectionCandidate.CandidateStatus.APPROVED).votesReceived(189).build();

        p1.getCandidates().addAll(List.of(c1, c2));
        el.getPositions().addAll(List.of(p1, p2, p3));
        return electionRepository.save(el);
    }
}
