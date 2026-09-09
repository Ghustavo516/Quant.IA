package com.quantia.login.application.usecase.implementation;

import com.quantia.login.application.port.out.UserGateway;
import com.quantia.login.application.usecase.RegisterUserUseCase;
import com.quantia.login.infrastructure.client.dto.UserRequest;
import org.slf4j.LoggerFactory;

import java.util.logging.Logger;

import static com.quantia.login.domain.rules.RequiredFieldsRule.checkRequiredFields;

public class RegisterUseCaseImpl implements RegisterUserUseCase {

    private final UserGateway userGateway;

    private static final Logger log = (Logger) LoggerFactory.getLogger(RegisterUserUseCase.class);

    public RegisterUseCaseImpl(UserGateway userGateway) {
        this.userGateway = userGateway;
    }

    @Override
    public void register(UserRequest userRequest) {
        checkRequiredFields(userRequest);
        userGateway.createUser(userRequest);
    }
}
