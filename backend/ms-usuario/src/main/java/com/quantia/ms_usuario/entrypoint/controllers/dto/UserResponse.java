package com.quantia.ms_usuario.entrypoint.controllers.dto;

import com.quantia.ms_usuario.domain.enums.RoleEnum;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UserResponse", description = "Representacao publica do usuario")
public record UserResponse(
        @Schema(description = "Identificador do usuario", example = "1")
        Long userId,

        @Schema(description = "Nome completo do usuario", example = "Gustavo Silva")
        String name,

        @Schema(description = "Nome de acesso unico", example = "gustavo")
        String username,

        @Schema(description = "E-mail unico do usuario", example = "gustavo@email.com")
        String email,

        @Schema(description = "Indica se o usuario esta ativo", example = "true")
        Boolean activeUser,

        @Schema(description = "Perfil de acesso", example = "USER")
        RoleEnum roleEnum
) {
}
