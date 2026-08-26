package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.AtivoRendaVariavelGateway;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.AtivoRendaVariavelEntityMapper;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@NoArgsConstructor
public class AtivoRendaVariavelGatewayImpl implements AtivoRendaVariavelGateway {

    private AtivoRendaVariavelGateway gateway;

    private AtivoRendaVariavelEntityMapper mapper;

    @Override
    public AtivoVariavelDomain saveOrUpdate(AtivoVariavelDomain domain) {
        return null;
    }
}
