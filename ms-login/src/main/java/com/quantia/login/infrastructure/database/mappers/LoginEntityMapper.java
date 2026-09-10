package com.quantia.login.infrastructure.database.mappers;

import com.quantia.login.domain.model.LoginDomain;
import com.quantia.login.infrastructure.database.entities.LoginEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LoginEntityMapper {

    LoginEntityMapper INSTANCE = Mappers.getMapper(LoginEntityMapper.class);

    @Mapping(target = "createdAt", expression = "java(loginEntity.getCreatedAt() != null ? loginEntity.getCreatedAt().atStartOfDay().atOffset(java.time.ZoneOffset.UTC) : null)")
    @Mapping(target = "updatedAt", expression = "java(loginEntity.getUpdatedAt() != null ? loginEntity.getUpdatedAt().atStartOfDay().atOffset(java.time.ZoneOffset.UTC) : null)")
    LoginDomain toDomain(LoginEntity loginEntity);

    @Mapping(target = "createdAt", expression = "java(loginDomain.getCreatedAt() != null ? loginDomain.getCreatedAt().toLocalDate() : null)")
    @Mapping(target = "updatedAt", expression = "java(loginDomain.getUpdatedAt() != null ? loginDomain.getUpdatedAt().toLocalDate() : null)")
    LoginEntity toDocument(LoginDomain loginDomain);

}
