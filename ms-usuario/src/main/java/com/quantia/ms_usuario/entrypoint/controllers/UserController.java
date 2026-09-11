package com.quantia.ms_usuario.entrypoint.controllers;

import com.quantia.ms_usuario.application.usecase.CreateUserUseCase;
import com.quantia.ms_usuario.application.usecase.DeleteUserUseCase;
import com.quantia.ms_usuario.application.usecase.GetUserUseCase;
import com.quantia.ms_usuario.application.usecase.ListUsersUseCase;
import com.quantia.ms_usuario.application.usecase.UpdateUserUseCase;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;
import com.quantia.ms_usuario.entrypoint.controllers.dto.UserRequest;
import com.quantia.ms_usuario.entrypoint.controllers.dto.UserResponse;
import com.quantia.ms_usuario.entrypoint.controllers.handlers.ApiError;
import com.quantia.ms_usuario.entrypoint.controllers.mappers.UserDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Endpoints para gerenciamento de usuarios")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final ListUsersUseCase listUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;

    @Operation(
            summary = "Criar usuario",
            description = "Cadastra um novo usuario no MS Usuario.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Usuario criado",
                            content = @Content(schema = @Schema(implementation = UserResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Dados invalidos",
                            content = @Content(schema = @Schema(implementation = ApiError.class))),
                    @ApiResponse(responseCode = "409", description = "Usuario ja existente",
                            content = @Content(schema = @Schema(implementation = ApiError.class)))
            }
    )
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest userRequest) {
        UserRequestDomain requestDomain = UserDtoMapper.INSTANCE.toDomain(userRequest);
        UserDomain userDomain = createUserUseCase.create(requestDomain);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDtoMapper.INSTANCE.toResponse(userDomain));
    }

    @Operation(
            summary = "Buscar usuario por ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                            content = @Content(schema = @Schema(implementation = UserResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado",
                            content = @Content(schema = @Schema(implementation = ApiError.class)))
            }
    )
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long userId) {
        UserDomain userDomain = getUserUseCase.getById(userId);
        return ResponseEntity.ok(UserDtoMapper.INSTANCE.toResponse(userDomain));
    }

    @Operation(
            summary = "Listar usuarios",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuarios encontrados",
                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = UserResponse.class))))
            }
    )
    @GetMapping
    public ResponseEntity<List<UserResponse>> list() {
        List<UserResponse> response = listUsersUseCase.list()
                .stream()
                .map(UserDtoMapper.INSTANCE::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Atualizar usuario",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario atualizado",
                            content = @Content(schema = @Schema(implementation = UserResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Dados invalidos",
                            content = @Content(schema = @Schema(implementation = ApiError.class))),
                    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado",
                            content = @Content(schema = @Schema(implementation = ApiError.class))),
                    @ApiResponse(responseCode = "409", description = "Usuario ja existente",
                            content = @Content(schema = @Schema(implementation = ApiError.class)))
            }
    )
    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> update(@PathVariable Long userId,
                                               @Valid @RequestBody UserRequest userRequest) {
        UserRequestDomain requestDomain = UserDtoMapper.INSTANCE.toDomain(userRequest);
        UserDomain userDomain = updateUserUseCase.update(userId, requestDomain);
        return ResponseEntity.ok(UserDtoMapper.INSTANCE.toResponse(userDomain));
    }

    @Operation(
            summary = "Excluir usuario",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Usuario excluido"),
                    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado",
                            content = @Content(schema = @Schema(implementation = ApiError.class)))
            }
    )
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> delete(@PathVariable Long userId) {
        deleteUserUseCase.delete(userId);
        return ResponseEntity.noContent().build();
    }
}
