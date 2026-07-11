package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.dto.CarteiraFilter;
import com.tracker.deepvalue.application.gateway.CarteiraGateway;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.CarteiraEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.CarteiraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.awt.print.Pageable;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CarteiraGatewayImpl implements CarteiraGateway {

    private final CarteiraRepository carteiraRepository;
    private final CarteiraEntityMapper mapper = CarteiraEntityMapper.INSTANCE;

    @Override
    public Optional<CarteiraDomain> findById(Long id) {
        return carteiraRepository.findById(id).flatMap(entity ->
                Optional.ofNullable(mapper.toCarteiraDomain(entity)));
    }

    @Override
    public Page<CarteiraDomain> findAll(CarteiraFilter filter, Pageable pageable) {
        return null;
    }

    @Override
    public CarteiraDomain saveOrUpdate(CarteiraDomain carteiraDomain) {
        CarteiraEntity entity = mapper.toCarteiraEntity(carteiraDomain);
        return mapper.toCarteiraDomain(carteiraRepository.save(entity));
    }

    @Override
    public void delete(CarteiraDomain carteiraDomain) {
        CarteiraEntity entity = mapper.toCarteiraEntity(carteiraDomain);
        carteiraRepository.delete(entity);
    }
}
