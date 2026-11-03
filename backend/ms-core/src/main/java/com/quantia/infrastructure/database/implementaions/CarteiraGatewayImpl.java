package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.CarteiraGateway;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.mappers.CarteiraEntityMapper;
import com.quantia.infrastructure.database.repository.CarteiraRepository;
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
    public Optional<CarteiraDomain> getCarteiraById(Long id) {
        return repository.findById(id).map(mapper::toCarteiraDomain);
    }

    @Override
    public List<CarteiraDomain> getAllCarteiras() {
        return repository.findAll().stream()
                .map(mapper::toCarteiraDomain).toList();
    }

    @Override
    public List<CarteiraDomain> getAllCarteirasByUsuarioId(Long userId) {
        return repository.buscarPorUsuario(userId).stream()
                .map(mapper::toCarteiraDomain).toList();
    }

    @Override
    public List<CarteiraDomain> getAllCarteirasByTelegramUserId(Long telegramUserId) {
        return repository.buscarPorTelegramUser(telegramUserId).stream()
                .map(mapper::toCarteiraDomain).toList();
    }

    @Override
    public List<CarteiraDomain> getByNome(String nome, Long userId) {
        return repository.buscaPorNome(nome, userId).stream()
                .map(mapper::toCarteiraDomain).toList();
    }

    @Override
    public List<CarteiraDomain> getByNomeAndTelegramUserId(String nome, Long telegramUserId) {
        return repository.buscaPorNomeETelegramUser(nome, telegramUserId).stream()
                .map(mapper::toCarteiraDomain).toList();
    }

    @Override
    public CarteiraDomain saveOrUpdateCarteira(CarteiraDomain domain) {
        var entity = mapper.toCarteiraEntityWithRelationships(domain);
        return mapper.toCarteiraDomain(repository.save(entity));
    }

    @Override
    public void deleteCarteira(CarteiraDomain domain) {
        var entity = mapper.toCarteiraEntity(domain);
        repository.delete(entity);
    }
}
