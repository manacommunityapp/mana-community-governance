package com.governance.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.governance.domain.election.model.ElectionCandidate;
import com.governance.domain.election.model.ElectionPosition;
import com.governance.domain.election.model.GovernanceElection;
import com.governance.domain.election.repository.CandidateRepository;
import com.governance.domain.election.repository.ElectionRepository;
import com.governance.domain.voting.model.VotingEvent;
import com.governance.domain.voting.repository.VoterEligibilityRepository;
import com.governance.domain.voting.repository.VotingEventRepository;
import com.governance.application.service.GovernanceVotingService;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.security.JwtTokenProvider;
import com.manacommunity.common.user.model.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Drives the HTTP API with real tokens; each test uses communities of its own. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GovernanceTenantIsolationTest {

    private static final String API = "/api/v1/governance";
    private static final AtomicLong IDS = new AtomicLong(1000);

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JwtTokenProvider tokens;
    @Autowired private ElectionRepository elections;
    @Autowired private CandidateRepository candidates;
    @Autowired private VotingEventRepository votes;
    @Autowired private VoterEligibilityRepository voters;
    @Autowired private GovernanceVotingService votingService;

    private long own;
    private long other;
    private String resident;
    private String admin;
    private String outsider;

    @BeforeEach
    void setUp() {
        own = IDS.incrementAndGet();
        other = IDS.incrementAndGet();
        resident = token("RESIDENT", own, "101");
        admin = token("COMMUNITY_ADMIN", own, "102");
        outsider = token("COMMUNITY_ADMIN", other, "101");
    }

    @Test
    void everythingNeedsAnAccessToken() throws Exception {
        for (String path : List.of("/committee/active", "/elections", "/meetings", "/minutes", "/proposals",
                "/resolutions", "/vault", "/voting")) {
            mvc.perform(get(API + path)).andExpect(status().isUnauthorized());
        }
        String refresh = tokens.generateRefreshToken(user("ADMIN", own, "1"));
        mvc.perform(as(refresh, get(API + "/meetings"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(as(admin, get("/actuator/metrics"))).andExpect(status().isForbidden());
    }

    @Test
    void anEmptyCommunityIsShownAsEmptyNotFilledWithSampleRecords() throws Exception {
        for (String path : List.of("/elections", "/meetings", "/minutes", "/proposals", "/resolutions", "/vault", "/voting")) {
            mvc.perform(as(resident, get(API + path))).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        }
        mvc.perform(as(resident, get(API + "/committee/active"))).andExpect(status().isNotFound());
    }

    @Test
    void aBodyCannotChooseCommunityOrOverwriteAnotherRecord() throws Exception {
        JsonNode theirs = create(outsider, "/meetings", "{\"title\":\"Theirs\",\"meetingType\":\"AGM\"}");
        assertEquals(other, theirs.get("communityId").asLong());

        JsonNode mine = create(admin, "/meetings", "{\"id\":\"" + theirs.get("id").asText() + "\",\"communityId\":" + other
                + ",\"title\":\"Mine\",\"meetingType\":\"AGM\",\"agendaItems\":[{\"title\":\"Item\",\"displayOrder\":1}]}");
        assertNotEquals(theirs.get("id").asText(), mine.get("id").asText());
        assertEquals(own, mine.get("communityId").asLong());
        assertEquals(own, mine.at("/agendaItems/0/communityId").asLong());

        mvc.perform(as(outsider, get(API + "/meetings/" + theirs.get("id").asText())))
                .andExpect(jsonPath("$.title").value("Theirs"));
    }

    @Test
    void recordsOfAnotherCommunityAreOutOfReach() throws Exception {
        String meeting = id(create(admin, "/meetings", "{\"title\":\"AGM\",\"meetingType\":\"AGM\"}"));
        String proposal = id(create(resident, "/proposals", proposalBody()));
        String resolution = id(create(admin, "/resolutions", "{\"title\":\"R\",\"result\":\"APPROVED\"}"));
        String action = id(create(admin, "/resolutions/" + resolution + "/actions", "{\"title\":\"Do it\"}"));
        String minutes = id(create(admin, "/minutes", minutesBody(meeting)));

        mvc.perform(as(outsider, get(API + "/meetings").param("communityId", "" + own))).andExpect(status().isForbidden());
        mvc.perform(as(outsider, get(API + "/meetings"))).andExpect(jsonPath("$", hasSize(0)));
        for (MockHttpServletRequestBuilder request : List.of(
                get(API + "/meetings/" + meeting),
                get(API + "/proposals/" + proposal),
                get(API + "/resolutions/" + resolution),
                get(API + "/minutes/" + minutes),
                post(API + "/meetings/" + meeting + "/attendance"),
                post(API + "/proposals/" + proposal + "/upvote"),
                put(API + "/proposals/" + proposal + "/review").param("status", "REJECTED"),
                put(API + "/resolutions/actions/" + action + "/status").param("status", "COMPLETED"),
                post(API + "/minutes/" + minutes + "/publish").param("secretarySignature", "x").param("presidentSignature", "y"))) {
            mvc.perform(as(outsider, request)).andExpect(status().isForbidden());
        }
        String platformAdmin = token("SUPER_ADMIN", other, null);
        mvc.perform(as(platformAdmin, get(API + "/meetings").param("communityId", "" + own)))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void residentsCannotDoAdminWork() throws Exception {
        String meeting = id(create(admin, "/meetings", "{\"title\":\"AGM\",\"meetingType\":\"AGM\"}"));
        String proposal = id(create(resident, "/proposals", proposalBody()));
        String minutes = id(create(admin, "/minutes", minutesBody(meeting)));
        for (MockHttpServletRequestBuilder request : List.of(
                body(post(API + "/meetings"), "{\"title\":\"x\",\"meetingType\":\"AGM\"}"),
                body(post(API + "/meetings/" + meeting + "/agenda"), "{\"title\":\"x\"}"),
                body(post(API + "/minutes"), minutesBody(meeting)),
                post(API + "/minutes/" + minutes + "/publish").param("secretarySignature", "x").param("presidentSignature", "y"),
                body(post(API + "/resolutions"), "{\"title\":\"R\",\"result\":\"APPROVED\"}"),
                body(post(API + "/vault"), "{\"title\":\"D\",\"category\":\"NOTICE\"}"),
                put(API + "/proposals/" + proposal + "/review").param("status", "PUBLISHED"))) {
            mvc.perform(as(resident, request)).andExpect(status().isForbidden());
        }
    }

    @Test
    void draftMinutesStayWithManagersAndPublishedMinutesAreFinal() throws Exception {
        String meeting = id(create(admin, "/meetings", "{\"title\":\"AGM\",\"meetingType\":\"AGM\"}"));
        JsonNode draft = create(admin, "/minutes", minutesBody(meeting));
        assertFalse(draft.get("published").asBoolean());
        String url = API + "/minutes/" + id(draft);

        mvc.perform(as(resident, get(url))).andExpect(status().isForbidden());
        mvc.perform(as(resident, get(API + "/minutes"))).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(as(admin, post(url + "/publish").param("secretarySignature", "S").param("presidentSignature", "P")))
                .andExpect(status().isOk());
        mvc.perform(as(resident, get(url))).andExpect(status().isOk());
        mvc.perform(as(admin, post(url + "/publish").param("secretarySignature", "Z").param("presidentSignature", "Z")))
                .andExpect(status().isConflict());
    }

    @Test
    void proposalsCarryTheirRealAuthorAndCountEachSupporterOnce() throws Exception {
        JsonNode proposal = create(resident, "/proposals",
                "{\"title\":\"T\",\"category\":\"OTHER\",\"description\":\"D\",\"submittedByMemberId\":1,"
                        + "\"submittedByMemberName\":\"President\",\"supportVotesCount\":500,\"status\":\"RESOLVED\"}");
        assertEquals("Person 101", proposal.get("submittedByMemberName").asText());
        assertNotEquals(1L, proposal.get("submittedByMemberId").asLong());
        assertEquals(1, proposal.get("supportVotesCount").asInt());
        assertEquals("SUBMITTED", proposal.get("status").asText());

        String upvote = API + "/proposals/" + id(proposal) + "/upvote";
        mvc.perform(as(resident, post(upvote))).andExpect(status().isConflict());
        mvc.perform(as(admin, post(upvote))).andExpect(status().isOk()).andExpect(jsonPath("$.supportVotesCount").value(2));
        mvc.perform(as(admin, post(upvote))).andExpect(status().isConflict());
    }

    @Test
    void attendanceIsRecordedForTheCallerOnly() throws Exception {
        String meeting = id(create(admin, "/meetings", "{\"title\":\"AGM\",\"meetingType\":\"AGM\",\"totalEligibleMembers\":4}"));
        String url = API + "/meetings/" + meeting + "/attendance";
        for (int i = 0; i < 2; i++) {
            mvc.perform(as(resident, post(url).param("memberId", "1").param("flatNumber", "Z-999")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.flatNumber").value("B-101"))
                    .andExpect(jsonPath("$.memberName").value("Person 101"));
        }
        mvc.perform(as(resident, get(API + "/meetings/" + meeting)))
                .andExpect(jsonPath("$.currentAttendanceCount").value(1))
                .andExpect(jsonPath("$.quorumAchieved").value(false));
    }

    @Test
    void aFlatVotesOnceWhateverTheRequestClaims() throws Exception {
        VotingEvent event = openVote(VotingEvent.EligibilityModel.ONE_VOTE_PER_FLAT);
        String cast = API + "/voting/" + event.getId() + "/cast";
        String yes = event.getOptions().get(0).getId().toString();
        String sameFlat = token("RESIDENT", own, "101");

        mvc.perform(as(resident, post(cast).param("selectedOptionId", java.util.UUID.randomUUID().toString())))
                .andExpect(status().isBadRequest());
        mvc.perform(as(resident, post(cast).param("selectedOptionId", yes))).andExpect(status().isOk());
        // A made-up member id and flat no longer buy a second vote, nor does a housemate's account.
        mvc.perform(as(resident, post(cast).param("selectedOptionId", yes).param("memberId", "77").param("flatNumber", "C-1")))
                .andExpect(status().isConflict());
        mvc.perform(as(sameFlat, post(cast).param("selectedOptionId", yes))).andExpect(status().isConflict());
        mvc.perform(as(token("RESIDENT", own, null), post(cast).param("selectedOptionId", yes))).andExpect(status().isConflict());
        mvc.perform(as(outsider, post(cast).param("selectedOptionId", yes))).andExpect(status().isForbidden());
        mvc.perform(as(token("SUPER_ADMIN", other, "9"), post(cast).param("selectedOptionId", yes))).andExpect(status().isForbidden());

        mvc.perform(as(resident, get(API + "/voting/" + event.getId())))
                .andExpect(jsonPath("$.totalBallotsCast").value(1))
                .andExpect(jsonPath("$.options[0].voteCount").value(1));
        mvc.perform(as(resident, get(API + "/voting/" + event.getId() + "/voter-status"))).andExpect(jsonPath("$.hasVoted").value(true));
        assertEquals(1, voters.countByVotingEventId(event.getId()));
    }

    @Test
    void ownerOnlyVotesNeedAPreparedVoterRoll() throws Exception {
        VotingEvent event = openVote(VotingEvent.EligibilityModel.OWNER_ONLY);
        mvc.perform(as(resident, post(API + "/voting/" + event.getId() + "/cast")
                .param("selectedOptionId", event.getOptions().get(0).getId().toString()))).andExpect(status().isConflict());
    }

    @Test
    void electionsTakeSelfNominationsAndOneVotePerFlat() throws Exception {
        GovernanceElection election = GovernanceElection.builder().title("E")
                .status(GovernanceElection.ElectionStatus.NOMINATION_OPEN).build();
        election.setCommunityId(own);
        election.getPositions().add(ElectionPosition.builder().election(election).positionTitle("President").build());
        election = elections.save(election);
        String position = mvcId(as(resident, get(API + "/elections")), "/0/positions/0/id");
        String nominate = API + "/elections/positions/" + position + "/nominate";

        mvc.perform(as(outsider, body(post(nominate), "{}"))).andExpect(status().isForbidden());
        JsonNode candidate = json.readTree(mvc.perform(as(resident, body(post(nominate),
                        "{\"memberId\":1,\"candidateName\":\"Someone Else\",\"votesReceived\":900,\"status\":\"APPROVED\",\"winner\":true}")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals("Person 101", candidate.get("candidateName").asText());
        assertEquals(0, candidate.get("votesReceived").asInt());
        assertEquals("NOMINATED", candidate.get("status").asText());
        assertFalse(candidate.get("winner").asBoolean());
        mvc.perform(as(resident, body(post(nominate), "{}"))).andExpect(status().isConflict());

        String vote = API + "/elections/candidates/" + id(candidate) + "/vote";
        mvc.perform(as(admin, post(vote))).andExpect(status().isConflict()); // voting not open yet

        ElectionCandidate approved = candidates.findById(java.util.UUID.fromString(id(candidate))).orElseThrow();
        approved.setStatus(ElectionCandidate.CandidateStatus.APPROVED);
        candidates.save(approved);
        election.setStatus(GovernanceElection.ElectionStatus.VOTING_ACTIVE);
        setElectionStatus(election);

        mvc.perform(as(admin, post(vote))).andExpect(status().isOk()).andExpect(jsonPath("$.votesReceived").value(1));
        mvc.perform(as(admin, post(vote))).andExpect(status().isConflict());
        mvc.perform(as(token("RESIDENT", own, "102"), post(vote))).andExpect(status().isConflict());
        mvc.perform(as(outsider, post(vote))).andExpect(status().isForbidden());
        mvc.perform(as(resident, post(vote))).andExpect(status().isOk()).andExpect(jsonPath("$.votesReceived").value(2));
    }

    @Autowired private org.springframework.jdbc.core.JdbcTemplate jdbc;

    private void setElectionStatus(GovernanceElection election) {
        assertEquals(1, jdbc.update("UPDATE governance_elections SET status = ? WHERE id = ?",
                election.getStatus().name(), election.getId()));
    }

    private VotingEvent openVote(VotingEvent.EligibilityModel model) {
        VotingEvent event = VotingEvent.builder().title("V").votingType(VotingEvent.VotingType.YES_NO)
                .eligibilityModel(model).options(new ArrayList<>()).totalEligibleVoters(10).build();
        event.setCommunityId(own);
        return votingService.createVotingEvent(event, List.of("Yes", "No"));
    }

    private JsonNode create(String token, String path, String body) throws Exception {
        return json.readTree(mvc.perform(as(token, body(post(API + path), body)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private String mvcId(MockHttpServletRequestBuilder request, String pointer) throws Exception {
        return json.readTree(mvc.perform(request).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).at(pointer).asText();
    }

    private static String proposalBody() {
        return "{\"title\":\"T\",\"category\":\"OTHER\",\"description\":\"D\"}";
    }

    private static String minutesBody(String meetingId) {
        return "{\"title\":\"M\",\"minutesBody\":\"B\",\"published\":true,\"meetingId\":\"" + meetingId + "\"}";
    }

    private static String id(JsonNode node) {
        return node.get("id").asText();
    }

    private static MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static MockHttpServletRequestBuilder as(String token, MockHttpServletRequestBuilder request) {
        return request.header("Authorization", "Bearer " + token);
    }

    private String token(String role, long communityId, String flat) {
        return tokens.generateToken(user(role, communityId, flat));
    }

    private static AppUser user(String role, long communityId, String flat) {
        long id = IDS.incrementAndGet();
        return AppUser.builder().id(id).email("u" + id + "@x.test").fullName("Person " + flat).role(role)
                .block(flat == null ? null : "B").flatNo(flat)
                .community(Community.builder().id(communityId).build()).build();
    }
}
