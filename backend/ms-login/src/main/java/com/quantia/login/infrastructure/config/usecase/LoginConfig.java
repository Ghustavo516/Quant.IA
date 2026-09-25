package com.quantia.login.infrastructure.config.usecase;

import com.quantia.login.application.usecase.SessionTokenUseCase;
import com.quantia.login.application.usecase.implementation.LoginUseCaseImpl;
import com.quantia.login.infrastructure.security.ClientIpResolver;
import com.quantia.login.infrastructure.security.JwtTokenProvider;
import com.quantia.login.infrastructure.security.RateLimitingFilter;
import com.quantia.login.infrastructure.security.SecurityAuditLogger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;

@Configuration
public class LoginConfig {

    @Bean
    public LoginUseCaseImpl loginUseCase(AuthenticationManager authenticationManager,
                                         JwtTokenProvider jwtTokenProvider,
                                         SecurityAuditLogger securityAuditLogger,
                                         RateLimitingFilter rateLimitingFilter,
                                         ClientIpResolver clientIpResolver,
                                         SessionTokenUseCase sessionTokenUseCase) {

        return new LoginUseCaseImpl(authenticationManager, jwtTokenProvider, securityAuditLogger,
                rateLimitingFilter, clientIpResolver, sessionTokenUseCase);
    }
}
