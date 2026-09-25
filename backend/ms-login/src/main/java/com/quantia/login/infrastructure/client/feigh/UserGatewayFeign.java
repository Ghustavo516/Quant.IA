package com.quantia.login.infrastructure.client.feigh;

import com.quantia.login.application.port.out.UserGateway;
import com.quantia.login.domain.model.UserDomain;
import com.quantia.login.infrastructure.client.dto.UserRequest;
import com.quantia.login.infrastructure.client.dto.UserResponse;
import com.quantia.login.infrastructure.client.mapper.UserMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserGatewayFeign implements UserGateway {

    private final UserClientFeign userClientFeign;

    public UserGatewayFeign(UserClientFeign userClientFeign) {
        this.userClientFeign = userClientFeign;
    }

    @Override
    public void createUser(UserRequest userRequest) {
        userClientFeign.createUser(userRequest);
    }

    @Override
    public Optional<UserDomain> getUserByUsername(String username) {
        UserResponse response = userClientFeign.getUserByUsername(username);
        return Optional.of(UserMapper.INSTANCE.toUserDomain(response));
    }
}
