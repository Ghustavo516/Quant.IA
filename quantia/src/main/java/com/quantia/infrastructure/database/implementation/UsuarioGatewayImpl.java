package com.quantia.infrastructure.database.implementation;

import com.quantia.application.gateway.UsuarioGateway;
import com.quantia.domain.model.UsuarioDomain;
import com.quantia.infrastructure.database.mappers.UsuarioEntityMapper;
import com.quantia.infrastructure.database.repository.UsuarioTelegramRepository;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UsuarioGatewayImpl implements UsuarioGateway {

    private final UsuarioTelegramRepository repository;

    private final UsuarioEntityMapper mapper;

    public UsuarioGatewayImpl(UsuarioTelegramRepository repository, UsuarioEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<UsuarioDomain> buscarPorTelegram(Long idTelegramUsuario) {
        return repository.findByIdTelegramUsuario(idTelegramUsuario).map(mapper::toDomain);
    }

    @Override
    public Optional<UsuarioDomain> buscarPorId(Long id) {

        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<UsuarioDomain> buscarParaAlteracao(Long id) {
        return repository.buscarParaAlteracao(id).map(mapper::toDomain);
    }

    @Override
    public UsuarioDomain salvar(UsuarioDomain usuario) {
        return mapper.toDomain(repository.save(mapper.toEntity(usuario)));
    }
}
