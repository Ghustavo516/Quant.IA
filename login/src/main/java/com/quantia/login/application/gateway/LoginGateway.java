package com.quantia.login.application.gateway;

import com.quantia.login.domain.model.LoginDomain;

import java.util.Optional;

public interface LoginGateway {

    void register(LoginDomain domain);

    Optional<LoginDomain> getUsername(String username);
}
