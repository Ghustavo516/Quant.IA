package com.quantia.login.application.usecase;

import com.quantia.login.domain.model.UserDomain;

import java.util.Optional;

public interface GetUserForLoginUseCase {

    Optional<UserDomain> getUserLogin(String username);
}
