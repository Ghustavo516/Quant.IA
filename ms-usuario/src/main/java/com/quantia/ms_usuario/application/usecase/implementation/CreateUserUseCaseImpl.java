package com.quantia.ms_usuario.application.usecase.implementation;

import com.quantia.ms_usuario.application.gateway.SecretKeyGenerator;
import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.application.usecase.CreateUserUseCase;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.domain.enums.RoleEnum;
import com.quantia.ms_usuario.domain.exceptions.UserAlreadyExistsException;
import com.quantia.ms_usuario.domain.model.UserRequestDomain;

import static com.quantia.ms_usuario.domain.rules.UserRequiredFieldsRule.checkRequiredFields;

public class CreateUserUseCaseImpl implements CreateUserUseCase {

    private final SecretKeyGenerator secretKeyGenerator;
    private final UserGateway userGateway;

    public CreateUserUseCaseImpl(SecretKeyGenerator secretKeyGenerator,
                                 UserGateway userGateway) {
        this.secretKeyGenerator = secretKeyGenerator;
        this.userGateway = userGateway;
    }

    @Override
    public UserDomain create(UserRequestDomain userRequestDomain) {
        checkRequiredFields(userRequestDomain);
        userGateway.findByUsername(userRequestDomain.username()).ifPresent(user -> {
            throw new UserAlreadyExistsException("User already exists");
        });

        UserDomain userDomain = new UserDomain(
                null,
                userRequestDomain.name(),
                userRequestDomain.username(),
                secretKeyGenerator.encode(userRequestDomain.password()),
                userRequestDomain.email(),
                userRequestDomain.activeUser() == null || userRequestDomain.activeUser(),
                userRequestDomain.roleEnum() == null ? RoleEnum.USER : userRequestDomain.roleEnum()
        );
        return userGateway.save(userDomain);
    }
}
