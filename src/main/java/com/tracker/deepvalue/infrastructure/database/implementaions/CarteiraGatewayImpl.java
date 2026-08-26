package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.CarteiraGateway;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.CarteiraEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.CarteiraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CarteiraGatewayImpl implements CarteiraGateway {

    private final CarteiraRepository repository;

    private final CarteiraEntityMapper mapper;

    @Override
    public Optional<CarteiraDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toCarteiraDomain);
    }

    @Override
    public List<CarteiraDomain> getAll() {
        return repository.findAll().stream()
                .map(mapper::toCarteiraDomain).toList();
    }

    @Override
    public CarteiraDomain save(CarteiraDomain domain) {
        var entity = mapper.toCarteiraEntity(domain);
        return mapper.toCarteiraDomain(repository.save(entity));
    }

    @Override
    public void delete(CarteiraDomain domain) {
        var entity = mapper.toCarteiraEntity(domain);
        repository.delete(entity);
    }
}
