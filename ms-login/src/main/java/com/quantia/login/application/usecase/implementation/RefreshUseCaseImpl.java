package com.quantia.login.application.usecase.implementation;

import com.quantia.login.application.port.out.UserGateway;
import com.quantia.login.application.usecase.RefreshTokenUseCase;
import com.quantia.login.application.usecase.SessionTokenUseCase;
import com.quantia.login.domain.model.AuthTokenDomain;
import com.quantia.login.domain.model.TokenInfoDomain;
import com.quantia.login.infrastructure.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Date;

public class RefreshUseCaseImpl implements RefreshTokenUseCase {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserGateway userGateway;
    private final SessionTokenUseCase sessionTokenUseCase;

    public RefreshUseCaseImpl(JwtTokenProvider jwtTokenProvider,
                              UserGateway userGateway,
                              SessionTokenUseCase sessionTokenUseCase) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userGateway = userGateway;
        this.sessionTokenUseCase = sessionTokenUseCase;
    }

    @Override
    public AuthTokenDomain refreshToken(String refreshToken) {

        try{
            TokenInfoDomain info = sessionTokenUseCase.validateRefreshToken(refreshToken);

            var user = userGateway.getUserByUsername(info.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            sessionTokenUseCase.revokeRefreshToken(refreshToken);
            String newRefreshToken = sessionTokenUseCase.generateRefreshToken(info.getUserId(), info.getUsername());
            String newAcessToken = jwtTokenProvider.generateAccessToken(user.getUsername(), user.getUserId(), user.getRoleEnum());

            Claims claims = jwtTokenProvider.extractClaimsAcessToken(newAcessToken);
            Date expireAt = jwtTokenProvider.extractExpirationDate(claims);

            return new AuthTokenDomain(newAcessToken, newRefreshToken, user.getUsername(),
                    user.getRoleEnum().name(), user.getUserId(), expireAt.toString());
        }catch (ExpiredJwtException e){
            throw new BadCredentialsException("Refresh token has expired. Please log in again");
        }catch (Exception e){
            throw new BadCredentialsException("Invalid refresh token. Please request a new one.");
        }
    }
}
