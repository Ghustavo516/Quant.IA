package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.EvolucaoRendaFixaGateway;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;
import com.quantia.infrastructure.database.mappers.EvolucaoRendaFixaEntityMapper;
import com.quantia.infrastructure.database.repository.EvolucaoRendaFixaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EvolucaoRendaFixaGatewayImpl implements EvolucaoRendaFixaGateway {

    private final EvolucaoRendaFixaRepository repository;

    private final EvolucaoRendaFixaEntityMapper mapper;

    @Override
    public Optional<EvolucaoRendaFixaDomain> getEvolucaoRendaFixaById(Long id) {
        return repository.findById(id).map(mapper::toEvolucaoRendaFixaDomain);
    }

    @Override
    public List<EvolucaoRendaFixaDomain> getAllEvolucoesRendaFixaByAtivoId(Long idAtivo) {
        return repository.buscarPorAtivo(idAtivo).stream()
                .map(mapper::toEvolucaoRendaFixaDomain).toList();
    }

    @Override
    public EvolucaoRendaFixaDomain saveOrUpdateEvolucaoRendaFixa(EvolucaoRendaFixaDomain domain) {
        var entity = mapper.toEvolucaoRendaFixaEntity(domain);
        return mapper.toEvolucaoRendaFixaDomain(repository.save(entity));
    }

    @Override
    public void deleteEvolucaoRendaFixa(EvolucaoRendaFixaDomain domain) {
        var entity = mapper.toEvolucaoRendaFixaEntity(domain);
        repository.delete(entity);
    }
}
