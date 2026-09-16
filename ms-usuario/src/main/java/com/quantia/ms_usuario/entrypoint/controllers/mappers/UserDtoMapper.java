package com.quantia.ms_usuario.entrypoint.controllers.mappers;

import com.ms.userDomain.gen.model.RoleEnumDto;
import com.ms.userDomain.gen.model.UserRequestDto;
import com.ms.userDomain.gen.model.UserResponseDto;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.enums.RoleEnum;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserDtoMapper {

    UserDtoMapper INSTANCE = Mappers.getMapper(UserDtoMapper.class);

    @Mapping(source = "roleEnum", target = "roleEnum", qualifiedByName = "toRoleEnum")
    UserRequestDomain toRequestDomain(UserRequestDto userRequestDto);

    @Mapping(source = "userId", target = "id")
    @Mapping(source = "roleEnum", target = "roleEnum", qualifiedByName = "toRoleEnumDto")
    UserResponseDto toResponse(UserDomain userDomain);

    List<UserResponseDto> toResponseDtos(List<UserDomain> userDomains);

    @Named("toRoleEnum")
    default RoleEnum mapRole(String role) {
        if (role == null) return null;
        return RoleEnum.valueOf(role.toUpperCase());
    }

    @Named("toRoleEnumDto")
    default RoleEnumDto mapRoleDto(String role) {
        if (role == null) return null;
        return RoleEnumDto.valueOf(role.toUpperCase());
    }
}
