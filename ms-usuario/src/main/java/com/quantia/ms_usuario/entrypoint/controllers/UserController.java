package com.quantia.ms_usuario.entrypoint.controllers;

import com.ms.userDomain.gen.api.UsuariosApi;
import com.ms.userDomain.gen.model.UserRequestDto;
import com.ms.userDomain.gen.model.UserResponseDto;
import com.quantia.ms_usuario.application.usecase.CreateUserUseCase;
import com.quantia.ms_usuario.application.usecase.DeleteUserUseCase;
import com.quantia.ms_usuario.application.usecase.GetByUsernameUseCase;
import com.quantia.ms_usuario.application.usecase.GetUserUseCase;
import com.quantia.ms_usuario.application.usecase.ListUsersUseCase;
import com.quantia.ms_usuario.application.usecase.UpdateUserUseCase;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;
import com.quantia.ms_usuario.entrypoint.controllers.presenters.UserPresenter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1")
public class UserController implements UsuariosApi{

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final GetByUsernameUseCase getByUsernameUseCase;
    private final ListUsersUseCase listUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;

    public UserController(CreateUserUseCase createUserUseCase,
                          GetUserUseCase getUserUseCase,
                          GetByUsernameUseCase getByUsernameUseCase,
                          ListUsersUseCase listUsersUseCase,
                          UpdateUserUseCase updateUserUseCase,
                          DeleteUserUseCase deleteUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.getByUsernameUseCase = getByUsernameUseCase;
        this.listUsersUseCase = listUsersUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
    }

    @Override
    public ResponseEntity<UserResponseDto> _createUser(UserRequestDto userRequestDto) {
        UserRequestDomain requestDomain = UserPresenter.toUserRequestDomain(userRequestDto);
        UserDomain domain = createUserUseCase.create(requestDomain);
        UserResponseDto responseDto = UserPresenter.toUserResponse(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @Override
    public ResponseEntity<Void> _deleteUser(Long userId) {
        deleteUserUseCase.delete(userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Override
    public ResponseEntity<UserResponseDto> _getUserById(Long userId) {
        UserDomain domain = getUserUseCase.getById(userId);
        UserResponseDto responseDto = UserPresenter.toUserResponse(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<UserResponseDto> _getUserByUsername(String username) {
        UserDomain domain = getByUsernameUseCase.getByUsername(username);
        UserResponseDto responseDto = UserPresenter.toUserResponse(domain);
        return ResponseEntity.ok(responseDto);
    }

    @Override
    public ResponseEntity<List<UserResponseDto>> _listUsers() {
        List<UserResponseDto> response = listUsersUseCase.list()
                .stream().map(UserPresenter::toUserResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<UserResponseDto> _updateUser(Long userId, UserRequestDto userRequestDto) {
        UserRequestDomain requestDomain = UserPresenter.toUserRequestDomain(userRequestDto);
        UserDomain domain = updateUserUseCase.update(userId, requestDomain);
        UserResponseDto responseDto = UserPresenter.toUserResponse(domain);
        return ResponseEntity.ok(responseDto);
    }
}
