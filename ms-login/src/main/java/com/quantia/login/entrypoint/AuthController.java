package com.quantia.login.entrypoint;

import com.ms.loginDomain.gen.api.AutenticaoApi;
import com.ms.loginDomain.gen.model.*;
import com.quantia.login.application.usecase.LoginUseCase;
import com.quantia.login.application.usecase.LogoutUseCase;
import com.quantia.login.application.usecase.RefreshTokenUseCase;
import com.quantia.login.application.usecase.RegisterUserUseCase;
import com.quantia.login.domain.exceptions.CredentialLoginNotFoundException;
import com.quantia.login.domain.model.AuthTokenDomain;
import com.quantia.login.domain.model.UserDomain;
import com.quantia.login.entrypoint.presenters.AuthPresenter;
import com.quantia.login.entrypoint.presenters.UserPresenter;
import com.quantia.login.infrastructure.client.dto.UserRequest;
import com.quantia.login.infrastructure.client.mapper.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/v1")
public class AuthController implements AutenticaoApi {

    private final LoginUseCase loginUseCase;
    private final LogoutUseCase logoutUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final RegisterUserUseCase registerUserUseCase;

    private final UserMapper userMapper;

    public AuthController(LoginUseCase loginUseCase, LogoutUseCase logoutUseCase,
                          RefreshTokenUseCase refreshTokenUseCase, RegisterUserUseCase registerUserUseCase, UserMapper userMapper) {
        this.loginUseCase = loginUseCase;
        this.logoutUseCase = logoutUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.registerUserUseCase = registerUserUseCase;
        this.userMapper = userMapper;
    }

    @Override
    public ResponseEntity<LoginResponseDto> _login(LoginRequestDto loginRequestDto) {
        if(loginRequestDto.getUsername().isBlank() || loginRequestDto.getPassword().isBlank()){
             throw new CredentialLoginNotFoundException("Login not found");
        }

        AuthTokenDomain authToken = loginUseCase.login(loginRequestDto.getUsername(), loginRequestDto.getPassword());
        LoginResponseDto response = AuthPresenter.toLoginResponse(authToken);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<LogoutResponseDto> _logout(LogoutRequestDto logoutRequestDto) {
        logoutUseCase.logout(logoutRequestDto.getRefreshToken());
        LogoutResponseDto response =  new LogoutResponseDto();
        response.setMessage("Refresh token revoked sucessfully");
        response.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<RefreshResponseDto> _refreshToken(RefreshTokenRequestDto refreshTokenRequestDto) {
        AuthTokenDomain refreshToken = refreshTokenUseCase.refreshToken(refreshTokenRequestDto.getRefreshToken());
        RefreshResponseDto response = AuthPresenter.toRefreshResponse(refreshToken);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<RegisterResponseDto> _register(RegisterRequestDto registerRequestDto) {
        UserRequest userRequest = userMapper.toUserRequestDto(registerRequestDto);
        registerUserUseCase.register(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
