package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.AtivoGateway;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.infrastructure.database.mappers.AtivoEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AtivoGatewayImpl implements AtivoGateway {

    private final AtivoRepository repository;

    private final AtivoEntityMapper mapper;

    @Override
    public Optional<AtivoDomain> getAtivoById(Long id) {
        return repository.findById(id).map(mapper::toAtivoDomain);
    }

    @Override
    public List<AtivoDomain> getAllAtivos() {
        return repository.findAll().stream()
                .map(mapper::toAtivoDomain).toList();
    }

    @Override
    public List<AtivoDomain> getAllAtivosByUsuarioId(Long idUsuario) {
        return repository.buscarPorUsuario(idUsuario).stream()
                .map(mapper::toAtivoDomain).toList();
    }

    @Override
    public AtivoDomain saveOrUpdateAtivo(AtivoDomain domain) {
        var entity = mapper.toAtivotEntity(domain);
        return mapper.toAtivoDomain(repository.save(entity));
    }

    @Override
    public void deleteAtivo(AtivoDomain domain) {
        var entity = mapper.toAtivotEntity(domain);
        repository.delete(entity);
    }
}
