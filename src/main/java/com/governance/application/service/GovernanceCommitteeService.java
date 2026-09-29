package com.governance.application.service;

import com.governance.domain.committee.model.CommitteeMember;
import com.governance.domain.committee.model.GovernanceCommittee;
import com.governance.domain.committee.repository.CommitteeRepository;
import com.governance.domain.election.model.ElectionCandidate;
import com.governance.domain.election.model.ElectionPosition;
import com.governance.domain.election.model.GovernanceElection;
import com.governance.domain.election.repository.CandidateRepository;
import com.governance.domain.election.repository.ElectionRepository;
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

    @Transactional(readOnly = true)
    public GovernanceCommittee getActiveCommittee(String communityId) {
        return committeeRepository.findByCommunityIdAndIsActiveTrue(communityId)
                .orElseGet(() -> seedSampleCommittee(communityId));
    }

    @Transactional(readOnly = true)
    public List<GovernanceElection> getAllElections(String communityId) {
        List<GovernanceElection> list = electionRepository.findByCommunityIdOrderByCreatedAtDesc(communityId);
        if (list.isEmpty()) {
            return List.of(seedSampleElection(communityId));
        }
        return list;
    }

    @Transactional
    public ElectionCandidate nominateCandidate(UUID positionId, ElectionCandidate candidate) {
        candidate.setStatus(ElectionCandidate.CandidateStatus.NOMINATED);
        candidate.setVotesReceived(0);
        return candidateRepository.save(candidate);
    }

    @Transactional
    public ElectionCandidate castCandidateVote(UUID candidateId) {
        ElectionCandidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found: " + candidateId));
        candidate.setVotesReceived(candidate.getVotesReceived() + 1);
        return candidateRepository.save(candidate);
    }

    private GovernanceCommittee seedSampleCommittee(String communityId) {
        GovernanceCommittee comm = GovernanceCommittee.builder()
                .committeeName("Management Committee 2024-2026")
                .termStart(LocalDate.now().minusYears(2))
                .termEnd(LocalDate.now().plusMonths(2))
                .isActive(true)
                .description("Elected resident executive committee responsible for community administration, maintenance oversight, and legal compliance.")
                .build();
        comm.setCommunityId(communityId);

        CommitteeMember m1 = CommitteeMember.builder().committee(comm).memberId(UUID.fromString("11111111-1111-1111-1111-111111111111")).memberName("Sandeep Kumar").flatNumber("B-402").roleTitle("President").responsibilityDomain("Governance, Legal & External Liaison").build();
        CommitteeMember m2 = CommitteeMember.builder().committee(comm).memberId(UUID.fromString("22222222-2222-2222-2222-222222222222")).memberName("Rahul Verma").flatNumber("A-201").roleTitle("Secretary").responsibilityDomain("Operations, Helpdesk & Communications").build();
        CommitteeMember m3 = CommitteeMember.builder().committee(comm).memberId(UUID.fromString("33333333-3333-3333-3333-333333333333")).memberName("Priya Menon").flatNumber("C-503").roleTitle("Treasurer").responsibilityDomain("Finance, Audits & Sinking Fund").build();
        CommitteeMember m4 = CommitteeMember.builder().committee(comm).memberId(UUID.fromString("44444444-4444-4444-4444-444444444444")).memberName("Arjun Mehta").flatNumber("Villa 12").roleTitle("Joint Secretary").responsibilityDomain("Security, CCTV & Infrastructure").build();
        CommitteeMember m5 = CommitteeMember.builder().committee(comm).memberId(UUID.fromString("55555555-5555-5555-5555-555555555555")).memberName("Kavita Rao").flatNumber("B-104").roleTitle("Committee Member").responsibilityDomain("Sports, Clubhouse & Cultural Events").build();

        comm.getMembers().addAll(List.of(m1, m2, m3, m4, m5));
        return committeeRepository.save(comm);
    }

    private GovernanceElection seedSampleElection(String communityId) {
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

        ElectionCandidate c1 = ElectionCandidate.builder().position(p1).memberId(UUID.fromString("11111111-1111-1111-1111-111111111111")).candidateName("Sandeep Kumar").flatNumber("B-402").profession("Software Architect").residentSinceYear("2021").candidateStatement("Focused on 100% digital governance transparency, solar energy integration, and upgrading community sports infrastructure.").status(ElectionCandidate.CandidateStatus.APPROVED).votesReceived(214).build();
        ElectionCandidate c2 = ElectionCandidate.builder().position(p1).memberId(UUID.fromString("66666666-6666-6666-6666-666666666666")).candidateName("Kishore V.").flatNumber("A-804").profession("Consultant").residentSinceYear("2020").candidateStatement("Committed to lowering maintenance charges and strict vendor audit benchmarks.").status(ElectionCandidate.CandidateStatus.APPROVED).votesReceived(189).build();

        p1.getCandidates().addAll(List.of(c1, c2));
        el.getPositions().addAll(List.of(p1, p2, p3));
        return electionRepository.save(el);
    }
}
