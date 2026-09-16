package com.quantia.ms_usuario.application.usecase.implementation;

import com.quantia.ms_usuario.application.gateway.SecretKeyGenerator;
import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.UpdateUserUseCase;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.enums.RoleEnum;
import com.quantia.ms_usuario.domain.exceptions.UserAlreadyExistsException;
import com.quantia.ms_usuario.domain.exceptions.UserNotFoundException;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;

import static com.quantia.ms_usuario.domain.rules.UserRequiredFieldsRule.checkRequiredFields;

public class UpdateUserUseCaseImpl implements UpdateUserUseCase {

    private final SecretKeyGenerator secretKeyGenerator;
    private final UserGateway userGateway;

    public UpdateUserUseCaseImpl(SecretKeyGenerator secretKeyGenerator,
                                 UserGateway userGateway) {
        this.secretKeyGenerator = secretKeyGenerator;
        this.userGateway = userGateway;
    }

    @Override
    public UserDomain update(Long userId, UserRequestDomain userRequestDomain) {
        checkRequiredFields(userRequestDomain);
        UserDomain currentUser = userGateway.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        userGateway.findByUsername(userRequestDomain.username())
                .filter(user -> !user.getUserId().equals(userId))
                .ifPresent(user -> {
                    throw new UserAlreadyExistsException("User already exists");
                });

        currentUser.setName(userRequestDomain.name());
        currentUser.setUsername(userRequestDomain.username());
        currentUser.setPassword(secretKeyGenerator.encode(userRequestDomain.password()));
        currentUser.setEmail(userRequestDomain.email());
        currentUser.setActiveUser(userRequestDomain.activeUser() == null || userRequestDomain.activeUser());
        currentUser.setRoleEnum(userRequestDomain.roleEnum() == null ? RoleEnum.USER : userRequestDomain.roleEnum());
        return userGateway.save(currentUser);
    }
}
