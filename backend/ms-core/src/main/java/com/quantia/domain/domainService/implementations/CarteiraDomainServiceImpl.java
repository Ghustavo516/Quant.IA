package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.CarteiraGateway;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CarteiraDomain;

import java.util.List;

public class CarteiraDomainServiceImpl implements CarteiraDomainService {

    private final CarteiraGateway gateway;

    public CarteiraDomainServiceImpl(CarteiraGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public CarteiraDomain getId(Long id) {
        return gateway.getCarteiraById(id).orElseThrow(() -> new ResourceNotFoundException("Carteira não encontrada"));
    }

    @Override
    public List<CarteiraDomain> getAll() {

        return gateway.getAllCarteiras();
    }

    @Override
    public List<CarteiraDomain> getAllByUsuarioId(Long userId) {
        return gateway.getAllCarteirasByUsuarioId(userId);
    }

    @Override
    public List<CarteiraDomain> getAllByTelegramUserId(Long telegramUserId) {
        return gateway.getAllCarteirasByTelegramUserId(telegramUserId);
    }

    @Override
    public List<CarteiraDomain> getByNome(String nome, Long userId) {
        return gateway.getByNome(nome, userId);
    }

    @Override
    public List<CarteiraDomain> getByNomeAndTelegramUserId(String nome, Long telegramUserId) {
        return gateway.getByNomeAndTelegramUserId(nome, telegramUserId);
    }

    @Override
    public CarteiraDomain save(CarteiraDomain domain) {
        return gateway.saveOrUpdateCarteira(domain);
    }

    @Override
    public void delete(CarteiraDomain domain) {
        gateway.deleteCarteira(domain);
    }
}
