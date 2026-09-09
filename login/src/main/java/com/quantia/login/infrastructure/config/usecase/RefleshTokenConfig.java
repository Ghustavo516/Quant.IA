package com.quantia.login.infrastructure.config.usecase;

import com.quantia.login.application.port.out.UserGateway;
import com.quantia.login.application.usecase.SessionTokenUseCase;
import com.quantia.login.application.usecase.implementation.RefreshUseCaseImpl;
import com.quantia.login.infrastructure.security.JwtTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RefleshTokenConfig {

    @Bean
    public RefreshUseCaseImpl refreshTokenUseCase(JwtTokenProvider jwtTokenProvider,
                                                  UserGateway userGateway,
                                                  SessionTokenUseCase sessionTokenUseCase) {
        return new RefreshUseCaseImpl(jwtTokenProvider, userGateway, sessionTokenUseCase);
    }
}
