package com.quantia.ms_usuario.entrypoint.controllers.mappers;

import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.enums.RoleEnum;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;
import com.quantia.ms_usuario.entrypoint.controllers.dto.UserRequest;
import com.quantia.ms_usuario.entrypoint.controllers.dto.UserResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-09-10T21:19:40-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.9 (Oracle Corporation)"
)
@Component
public class UserDtoMapperImpl implements UserDtoMapper {

    @Override
    public UserRequestDomain toDomain(UserRequest userRequest) {
        if ( userRequest == null ) {
            return null;
        }

        String name = null;
        String username = null;
        String password = null;
        String email = null;
        RoleEnum roleEnum = null;
        Boolean activeUser = null;

        name = userRequest.name();
        username = userRequest.username();
        password = userRequest.password();
        email = userRequest.email();
        roleEnum = userRequest.roleEnum();
        activeUser = userRequest.activeUser();

        UserRequestDomain userRequestDomain = new UserRequestDomain( name, username, password, email, roleEnum, activeUser );

        return userRequestDomain;
    }

    @Override
    public UserResponse toResponse(UserDomain userDomain) {
        if ( userDomain == null ) {
            return null;
        }

        Long userId = null;
        String name = null;
        String username = null;
        String email = null;
        Boolean activeUser = null;
        RoleEnum roleEnum = null;

        userId = userDomain.getUserId();
        name = userDomain.getName();
        username = userDomain.getUsername();
        email = userDomain.getEmail();
        activeUser = userDomain.getActiveUser();
        roleEnum = userDomain.getRoleEnum();

        UserResponse userResponse = new UserResponse( userId, name, username, email, activeUser, roleEnum );

        return userResponse;
    }
}
