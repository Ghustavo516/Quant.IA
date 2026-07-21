package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.CarteiraGateway;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.exception.CarteiraNotFoundException;
import com.tracker.deepvalue.domain.model.CarteiraDomain;

import java.util.List;

public class CarteiraDomainServiceImpl implements CarteiraDomainService {

    private final CarteiraGateway carteiraGateway;

    public CarteiraDomainServiceImpl(CarteiraGateway carteiraGateway) {
        this.carteiraGateway = carteiraGateway;
    }

    @Override
    public CarteiraDomain consultaPorId(Long idCarteira) {
        return carteiraGateway.buscaCarterira(idCarteira)
                .orElseThrow(CarteiraNotFoundException::new);
    }

    @Override
    public List<CarteiraDomain> consultaAllCarteira() {
        List<CarteiraDomain> carteira = carteiraGateway.buscaTodasCarteiras();

        if(carteira.isEmpty()){
            throw new CarteiraNotFoundException();
        }
        return carteira;
    }

    @Override
    public CarteiraDomain cadastraCarteria(CarteiraDomain domain) {
        return carteiraGateway.cadastraCarteira(domain);
    }

    @Override
    public void encerraCarteira(CarteiraDomain carteiraDomain) {
        carteiraGateway.encerra(carteiraDomain);
    }
}
