package com.quantia.ms_usuario.entrypoint.controllers.mappers;

import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;
import com.quantia.ms_usuario.entrypoint.controllers.dto.UserRequest;
import com.quantia.ms_usuario.entrypoint.controllers.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserDtoMapper {

    UserDtoMapper INSTANCE = Mappers.getMapper(UserDtoMapper.class);

    UserRequestDomain toDomain(UserRequest userRequest);

    UserResponse toResponse(UserDomain userDomain);
}
