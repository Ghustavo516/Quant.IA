package com.quantia.entrypoint.controllers.mappers;

import com.quantia.domain.model.UsuarioDomain;
import com.quantia.generated.model.UsuarioResponseDto;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        uses = {CarteiraDtoMapper.class, MercadoDtoMapper.class},
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UsuarioDtoMapper {
    UsuarioResponseDto toResponse(UsuarioDomain usuario);
}
