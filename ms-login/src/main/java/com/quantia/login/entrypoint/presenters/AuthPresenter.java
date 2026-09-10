package com.quantia.login.entrypoint.presenters;

import com.ms.loginDomain.gen.model.LoginResponseDto;
import com.ms.loginDomain.gen.model.RefreshResponseDto;
import com.ms.loginDomain.gen.model.RegisterRequestDto;
import com.quantia.login.domain.model.AuthTokenDomain;
import com.quantia.login.domain.model.LoginDomain;
import com.quantia.login.entrypoint.mappers.AuthDtoMapper;

public class AuthPresenter {

    public static LoginResponseDto toLoginResponse(AuthTokenDomain authTokenDomain){
        return AuthDtoMapper.INSTANCE.toLoginResponseDto(authTokenDomain);
    }

    public static RefreshResponseDto toRefreshResponse(AuthTokenDomain authTokenDomain){
        return AuthDtoMapper.INSTANCE.toRefreshResponseDto(authTokenDomain);
    }

    public static LoginDomain toLoginDomain(RegisterRequestDto registerRequestDto) {
        return AuthDtoMapper.INSTANCE.toLoginDomain(registerRequestDto);
    }
}
