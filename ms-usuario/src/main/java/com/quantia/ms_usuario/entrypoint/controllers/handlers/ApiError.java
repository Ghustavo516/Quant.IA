package com.quantia.ms_usuario.entrypoint.controllers.handlers;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ApiError", description = "Resposta padrao para erros da API")
public record ApiError(
        @Schema(description = "Codigo HTTP", example = "404")
        Integer status,

        @Schema(description = "Titulo do erro", example = "User not found")
        String error,

        @Schema(description = "Detalhe do erro", example = "User not found")
        String message,

        @Schema(description = "Caminho chamado", example = "/usuario/v1/users/1")
        String path
) {
}
