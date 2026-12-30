package com.quantia.infrastructure.database.implementation;

import com.quantia.application.gateway.AtivoMercadoGateway;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.database.mappers.AtivoEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;

import org.springframework.dao.DataIntegrityViolationException;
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
        try {
            return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(ativo)));
        } catch (DataIntegrityViolationException exception) {
            throw new BadRequestException("Não foi possível cadastrar o ativo; verifique se o ticket já existe");
        }
    }
}
