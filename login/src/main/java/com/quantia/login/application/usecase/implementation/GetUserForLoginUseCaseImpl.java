package com.quantia.login.application.usecase.implementation;

import com.quantia.login.application.usecase.GetUserForLoginUseCase;
import com.quantia.login.domain.model.UserDomain;

import java.util.Optional;

public class GetUserForLoginUseCaseImpl implements GetUserForLoginUseCase {

    @Override
    public Optional<UserDomain> getUserLogin(String username) {
        return Optional.empty();
    }
}
