package com.quantia.login.application.port.out;

import com.quantia.login.domain.model.UserDomain;
import com.quantia.login.infrastructure.client.dto.UserRequest;

import java.util.Optional;

public interface UserGateway {

    void createUser(UserRequest userRequest);

    Optional<UserDomain> getUserByUsername(String username);
}
