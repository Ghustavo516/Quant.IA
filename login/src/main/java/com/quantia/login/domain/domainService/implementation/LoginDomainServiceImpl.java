package com.quantia.login.domain.domainService.implementation;

import com.quantia.login.application.gateway.LoginGateway;
import com.quantia.login.domain.domainService.LoginDomainService;
import com.quantia.login.domain.exceptions.CredentialLoginAlreadyExistsException;

public class LoginDomainServiceImpl implements LoginDomainService {

    private final LoginGateway loginGateway;

    public LoginDomainServiceImpl(LoginGateway loginGateway) {
        this.loginGateway = loginGateway;
    }

    @Override
    public void checkExistsUsername(String username) {
        if(loginGateway.getUsername(username).isPresent()){
            throw new CredentialLoginAlreadyExistsException("Username already exists");
        }
    }
}
