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

    private final CarteiraRepository carteiraRepository;
    private final CarteiraEntityMapper carteiraMapper = CarteiraEntityMapper.INSTANCE;

    @Override
    public Optional<CarteiraDomain> buscaCarterira(Long id) {
        return carteiraRepository.findById(id).flatMap(entity ->
                Optional.ofNullable(carteiraMapper.toCarteiraDomain(entity)));
    }

    @Override
    public List<CarteiraDomain> buscaTodasCarteiras() {
        List<CarteiraEntity> entities = carteiraRepository.findAll();
        return carteiraMapper.listToCarteiraDomain(entities);
    }

    @Override
    public CarteiraDomain cadastraCarteira(CarteiraDomain carteiraDomain) {
        CarteiraEntity entity = carteiraMapper.toCarteiraEntity(carteiraDomain);
        return carteiraMapper.toCarteiraDomain(carteiraRepository.save(entity));
    }

    @Override
    public void encerra(CarteiraDomain carteiraDomain) {
        CarteiraEntity entity = carteiraMapper.toCarteiraEntity(carteiraDomain);
        carteiraRepository.delete(entity);
    }
}
