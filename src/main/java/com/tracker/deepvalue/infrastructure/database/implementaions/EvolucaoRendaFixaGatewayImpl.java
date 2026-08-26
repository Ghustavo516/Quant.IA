package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.EvolucaoRendaFixaGateway;
import com.tracker.deepvalue.domain.model.EvolucaoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.EvolucaoRendaFixaEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.EvolucaoRendaFixaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EvolucaoRendaFixaGatewayImpl implements EvolucaoRendaFixaGateway {

    private final EvolucaoRendaFixaRepository repository;

    private final EvolucaoRendaFixaEntityMapper mapper;

    @Override
    public Optional<EvolucaoRendaFixaDomain> getId(Long id) {
        return Optional.empty();
    }

    @Override
    public EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain) {
        return null;
    }

    @Override
    public void delete(EvolucaoRendaFixaDomain domain) {

    }
}
