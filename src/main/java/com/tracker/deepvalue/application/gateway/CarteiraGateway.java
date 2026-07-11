package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.application.dto.CarteiraFilter;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import org.springframework.data.domain.Page;

import java.awt.print.Pageable;
import java.util.Optional;

public interface CarteiraGateway {

    Optional<CarteiraDomain> findById(Long id);

    Page<CarteiraDomain> findAll(CarteiraFilter filter, Pageable pageable);

    CarteiraDomain saveOrUpdate(CarteiraDomain carteiraDomain);

    void delete(CarteiraDomain carteiraDomain);
}
