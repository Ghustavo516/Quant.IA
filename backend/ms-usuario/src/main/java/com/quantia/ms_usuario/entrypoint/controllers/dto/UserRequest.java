package com.quantia.ms_usuario.entrypoint.controllers.dto;

import com.quantia.ms_usuario.domain.enums.RoleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "UserRequest", description = "Dados para criacao ou atualizacao de usuario")
public record UserRequest(
        @Schema(description = "Nome completo do usuario", example = "Gustavo Silva")
        @NotBlank String name,

        @Schema(description = "Nome de acesso unico", example = "gustavo")
        @NotBlank String username,

        @Schema(description = "Senha do usuario", example = "senha123")
        String password,

        @Schema(description = "E-mail unico do usuario", example = "gustavo@email.com")
        @Email @NotBlank String email,

        @Schema(description = "Perfil de acesso", example = "USER")
        RoleEnum roleEnum,

        @Schema(description = "Indica se o usuario esta ativo", example = "true")
        Boolean activeUser
) {
}
