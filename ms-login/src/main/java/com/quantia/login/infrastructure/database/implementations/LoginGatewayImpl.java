package com.quantia.login.infrastructure.database.implementations;

import com.quantia.login.application.gateway.LoginGateway;
import com.quantia.login.domain.model.LoginDomain;
import com.quantia.login.infrastructure.database.entities.LoginEntity;
import com.quantia.login.infrastructure.database.mappers.LoginEntityMapper;
import com.quantia.login.infrastructure.database.repositories.LoginRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginGatewayImpl implements LoginGateway {

    private final LoginRepository loginRepository;

    @Override
    public void register(LoginDomain loginDomain) {
        LoginEntity loginEntity = LoginEntityMapper.INSTANCE.toDocument(loginDomain);
        loginRepository.save(loginEntity);
    }

    @Override
    public Optional<LoginDomain> getUsername(String username) {
        LoginEntity loginEntity = loginRepository.findByUsername(username);

        if(loginEntity != null){
            return Optional.of(LoginEntityMapper.INSTANCE.toDomain(loginEntity));
        }
        return Optional.empty();
    }
}

