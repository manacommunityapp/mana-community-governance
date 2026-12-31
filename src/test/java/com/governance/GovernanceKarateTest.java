package com.governance;

import com.intuit.karate.junit5.Karate;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.security.JwtTokenProvider;
import com.manacommunity.common.user.model.AppUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class GovernanceKarateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Karate.Test
    Karate governanceApi() {
        AppUser resident = AppUser.builder()
                .id(101L).email("res@gov.test").fullName("Gov Resident").role("MEMBER")
                .community(Community.builder().id(1L).name("Gov Society").build()).build();
        AppUser admin = AppUser.builder()
                .id(102L).email("adm@gov.test").fullName("Gov Admin").role("ADMIN")
                .community(Community.builder().id(1L).name("Gov Society").build()).build();

        System.setProperty("karate.baseUrl", "http://localhost:" + port);
        System.setProperty("karate.residentToken", jwtTokenProvider.generateToken(resident));
        System.setProperty("karate.adminToken", jwtTokenProvider.generateToken(admin));
        return Karate.run("classpath:karate/governance.feature");
    }
}
