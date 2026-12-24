package com.governance;

import com.manacommunity.common.exception.GlobalExceptionHandler;
import com.manacommunity.common.security.JwtKeyStore;
import com.manacommunity.common.security.JwtTokenProvider;
import com.manacommunity.common.security.RestAccessDeniedHandler;
import com.manacommunity.common.security.RestAuthenticationEntryPoint;
import com.manacommunity.common.util.SecurityErrorWriter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
@Import({
        GlobalExceptionHandler.class,
        JwtKeyStore.class,
        JwtTokenProvider.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        SecurityErrorWriter.class
})
public class GovernanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GovernanceApplication.class, args);
    }
}
