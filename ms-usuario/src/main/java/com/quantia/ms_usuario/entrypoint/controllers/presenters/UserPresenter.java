package com.quantia.ms_usuario.entrypoint.controllers.presenters;

import com.ms.userDomain.gen.model.UserRequestDto;
import com.ms.userDomain.gen.model.UserResponseDto;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;
import com.quantia.ms_usuario.entrypoint.controllers.mappers.UserDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class UserPresenter {

    public static UserRequestDomain toUserRequestDomain(UserRequestDto requestDto){
        return UserDtoMapper.INSTANCE.toRequestDomain(requestDto);
    }

    public static UserResponseDto toUserResponse(UserDomain userDomain){
        return UserDtoMapper.INSTANCE.toResponse(userDomain);
    }
}
