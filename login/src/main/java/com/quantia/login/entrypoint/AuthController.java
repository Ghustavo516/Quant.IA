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
import com.quantia.login.entrypoint.presenters.UserPresenter;
import com.quantia.login.infrastructure.client.dto.UserRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/1")
public class AuthController implements AutenticaoApi {

    private final LoginUseCase loginUseCase;
    private final LogoutUseCase logoutUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final RegisterUserUseCase registerUserUseCase;

    public AuthController(LoginUseCase loginUseCase, LogoutUseCase logoutUseCase,
                          RefreshTokenUseCase refreshTokenUseCase, RegisterUserUseCase registerUserUseCase) {
        this.loginUseCase = loginUseCase;
        this.logoutUseCase = logoutUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.registerUserUseCase = registerUserUseCase;
    }

    @Override
    public ResponseEntity<LoginResponseDto> _login(LoginRequestDto loginRequestDto) {
        if(loginRequestDto.getUsername().isBlank() || loginRequestDto.getPassword().isBlank()){
             throw new CredentialLoginNotFoundException("Login not found");
        }

        //Continuar a parir daqui: falta terminar de fazer as controllers e toda parte da infraestrutura do microservice de login
        AuthTokenDomain authToken = loginUseCase.login(loginRequestDto.getUsername(), loginRequestDto.getPassword())
        return null;
    }

    @Override
    public ResponseEntity<LogoutResponseDto> _logout(LogoutRequestDto logoutRequestDto) {
        return null;
    }

    @Override
    public ResponseEntity<RefreshResponseDto> _refreshToken(RefreshTokenRequestDto refreshTokenRequestDto) {
        return null;
    }

    @Override
    public ResponseEntity<RegisterResponseDto> _register(RegisterRequestDto registerRequestDto) {
        UserDomain userDomain = UserPresenter.toUserDomain(registerRequestDto);
        registerUserUseCase.register(userDomain);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
