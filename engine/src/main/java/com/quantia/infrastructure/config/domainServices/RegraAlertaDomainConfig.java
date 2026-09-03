
package com.quantia.infrastructure.config.domainServices;

import com.quantia.application.gateway.RegraAlertaGateway;
import com.quantia.domain.domainService.implementations.RegraAlertaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RegraAlertaDomainConfig {

    @Bean
    public RegraAlertaDomainServiceImpl regraAlertaDomainService(RegraAlertaGateway gateway){
        return new RegraAlertaDomainServiceImpl(gateway);
    }
}
