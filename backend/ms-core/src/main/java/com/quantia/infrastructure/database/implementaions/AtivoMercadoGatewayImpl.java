package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.AtivoMercadoGateway;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.database.mappers.AtivoEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AtivoMercadoGatewayImpl implements AtivoMercadoGateway {

    private final AtivoMercadoRepository repository;
    private final AtivoEntityMapper mapper;

    public AtivoMercadoGatewayImpl(AtivoMercadoRepository repository, AtivoEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<AtivoVariavelDomain> listar() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<AtivoVariavelDomain> buscarPorTicket(String ticket) {
        return repository.findByCodigoIgnoreCase(ticket).map(mapper::toDomain);
    }

    @Override
    public AtivoVariavelDomain salvar(AtivoVariavelDomain ativo) {
        return mapper.toDomain(repository.save(mapper.toEntity(ativo)));
    }
}
