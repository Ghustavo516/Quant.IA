package com.quantia.login.infrastructure.client.mapper;

import com.ms.loginDomain.gen.model.RegisterRequestDto;
import com.quantia.login.domain.enums.RoleEnum;
import com.quantia.login.domain.model.UserDomain;
import com.quantia.login.infrastructure.client.dto.RoleEnumDto;
import com.quantia.login.infrastructure.client.dto.UserRequest;
import com.quantia.login.infrastructure.client.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    // RESPONSE → DOMAIN
    @Mapping(source = "id", target = "userId")
    @Mapping(source = "roleEnum", target = "roleEnum", qualifiedByName = "dtoToDomain")
    UserDomain toUserDomain(UserResponse userResponse);

    // REGISTER REQUEST → DOMAIN
    @Mapping(source = "roleEnum", target = "roleEnum", qualifiedByName = "dtoToDomain")
    UserDomain toUserDomain(RegisterRequestDto requestDto);

    // DOMAIN → REQUEST
    @Mapping(source = "roleEnum", target = "roleEnum", qualifiedByName = "domainToDto")
    UserRequest toUserRequest(UserDomain userDomain);

    UserRequest toUserRequestDto(RegisterRequestDto requestDto);

    // ================= ENUM MAPPERS =================
    @Named("dtoToDomain")
    default RoleEnum dtoToDomain(RoleEnumDto roleEnumDto) {
        return roleEnumDto == null
                ? null
                : RoleEnum.valueOf(roleEnumDto.name());
    }

    @Named("dtoToDomain")
    default RoleEnum dtoToDomain(com.ms.loginDomain.gen.model.RoleEnumDto roleEnumDto) {
        return roleEnumDto == null
                ? null
                : RoleEnum.valueOf(roleEnumDto.name());
    }

    @Named("domainToDto")
    default RoleEnumDto domainToDto(RoleEnum roleEnum) {
        return roleEnum == null
                ? null
                : RoleEnumDto.valueOf(roleEnum.name());
    }
}
