package com.quantia.login.infrastructure.config.domainService;

import com.quantia.login.application.gateway.LoginGateway;
import com.quantia.login.domain.domainService.implementation.LoginDomainServiceImpl;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoginDomainServiceConfig {

    public LoginDomainServiceImpl loginDomainService(LoginGateway loginGateway){
        return new LoginDomainServiceImpl(loginGateway);
    }
}
