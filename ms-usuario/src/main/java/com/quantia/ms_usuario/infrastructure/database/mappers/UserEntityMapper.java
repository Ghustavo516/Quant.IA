package com.quantia.ms_usuario.infrastructure.database.mappers;

import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.infrastructure.database.entities.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserEntityMapper {

    UserEntityMapper INSTANCE = Mappers.getMapper(UserEntityMapper.class);

    UserDomain toDomain(UserEntity userEntity);

    UserEntity toEntity(UserDomain userDomain);
}
