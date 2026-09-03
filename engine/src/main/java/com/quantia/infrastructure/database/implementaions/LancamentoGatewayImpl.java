package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.LancamentoGateway;
import com.quantia.domain.model.LancamentoDomain;
import com.quantia.infrastructure.database.mappers.LancamentoEntityMapper;
import com.quantia.infrastructure.database.repository.LancamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LancamentoGatewayImpl implements LancamentoGateway {

    private final LancamentoRepository repository;

    private  final LancamentoEntityMapper mapper;

    @Override
    public Optional<LancamentoDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toLancamentoDomain);
    }

    @Override
    public List<LancamentoDomain> getAll() {
        return repository.findAll().stream()
                .map(mapper::toLancamentoDomain).toList();
    }

    @Override
    public void delete(LancamentoDomain domain) {
        var entity = mapper.toLancamentoEntity(domain);
        repository.delete(entity);
    }
}
