package com.quantia.login.entrypoint.presenters;

import com.ms.loginDomain.gen.model.RegisterRequestDto;
import com.quantia.login.domain.model.UserDomain;
import com.quantia.login.infrastructure.client.mapper.UserMapper;

public class UserPresenter {

    public static UserDomain toUserDomain(RegisterRequestDto registerRequestDto){
        return UserMapper.INSTANCE.toUserDomain(registerRequestDto);
    }
}
