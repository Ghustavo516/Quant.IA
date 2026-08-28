
package com.tracker.deepvalue.infrastructure.config.domainServices;

import com.tracker.deepvalue.application.gateway.RegraAlertaGateway;
import com.tracker.deepvalue.domain.domainService.implementations.RegraAlertaDomainServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RegraAlertaDomainConfig {

    @Bean
    public RegraAlertaDomainServiceImpl regraAlertaDomainService(RegraAlertaGateway gateway){
        return new RegraAlertaDomainServiceImpl(gateway);
    }
}
