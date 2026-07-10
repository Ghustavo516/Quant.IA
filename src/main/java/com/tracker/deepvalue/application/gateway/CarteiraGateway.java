package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.application.dto.CarteiraFilter;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import org.springframework.data.domain.Page;

import java.awt.print.Pageable;

public interface CarteiraGateway {

    CarteiraDomain getById(Long id);

    Page<CarteiraDomain> findAll(CarteiraFilter filter, Pageable pageable);

    void save (CarteiraDomain carteiraDomain);

    void delete(CarteiraDomain carteiraDomain);
}
