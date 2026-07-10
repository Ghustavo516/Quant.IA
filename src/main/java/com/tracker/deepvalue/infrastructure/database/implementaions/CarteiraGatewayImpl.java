package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.dto.CarteiraFilter;
import com.tracker.deepvalue.application.gateway.CarteiraGateway;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import org.springframework.data.domain.Page;

import java.awt.print.Pageable;

public class CarteiraGatewayImpl implements CarteiraGateway {

    @Override
    public CarteiraDomain getById(Long id) {
        return null;
    }

    @Override
    public Page<CarteiraDomain> findAll(CarteiraFilter filter, Pageable pageable) {
        return null;
    }

    @Override
    public void save(CarteiraDomain carteiraDomain) {

    }

    @Override
    public void delete(CarteiraDomain carteiraDomain) {

    }
}
