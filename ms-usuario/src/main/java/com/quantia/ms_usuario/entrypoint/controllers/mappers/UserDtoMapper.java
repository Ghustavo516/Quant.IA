package com.quantia.ms_usuario.entrypoint.controllers.mappers;

import com.ms.userDomain.gen.model.UserRequestDto;
import com.ms.userDomain.gen.model.UserResponseDto;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserDtoMapper {

    UserDtoMapper INSTANCE = Mappers.getMapper(UserDtoMapper.class);

    UserRequestDomain toDomain(UserRequestDto userRequestDto);

    UserResponseDto toResponse(UserDomain userDomain);
}
