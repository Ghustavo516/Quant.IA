package com.quantia.ms_usuario.infrastructure.database.mappers;

import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.infrastructure.database.entities.UserEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-09-10T21:19:40-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.9 (Oracle Corporation)"
)
@Component
public class UserEntityMapperImpl implements UserEntityMapper {

    @Override
    public UserDomain toDomain(UserEntity userEntity) {
        if ( userEntity == null ) {
            return null;
        }

        UserDomain userDomain = new UserDomain();

        userDomain.setUserId( userEntity.getUserId() );
        userDomain.setName( userEntity.getName() );
        userDomain.setUsername( userEntity.getUsername() );
        userDomain.setPassword( userEntity.getPassword() );
        userDomain.setEmail( userEntity.getEmail() );
        userDomain.setActiveUser( userEntity.getActiveUser() );
        userDomain.setRoleEnum( userEntity.getRoleEnum() );

        return userDomain;
    }

    @Override
    public UserEntity toEntity(UserDomain userDomain) {
        if ( userDomain == null ) {
            return null;
        }

        UserEntity userEntity = new UserEntity();

        userEntity.setUserId( userDomain.getUserId() );
        userEntity.setName( userDomain.getName() );
        userEntity.setUsername( userDomain.getUsername() );
        userEntity.setPassword( userDomain.getPassword() );
        userEntity.setEmail( userDomain.getEmail() );
        userEntity.setActiveUser( userDomain.getActiveUser() );
        userEntity.setRoleEnum( userDomain.getRoleEnum() );

        return userEntity;
    }
}
