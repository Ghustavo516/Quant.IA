package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.LancamentoRendaVariavelGateway;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoEntity;
import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import com.tracker.deepvalue.infrastructure.database.entities.LancamentoVariavelEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.LancamentoRendaVariavelEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.LancamentoRendaVariavelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoRendaVariavelGatewayImpl implements LancamentoRendaVariavelGateway {

    private final LancamentoRendaVariavelRepository repository;

    private final LancamentoRendaVariavelEntityMapper mapper;

    @Override
    public LancamentoVariavelDomain saveOrUpdate(LancamentoVariavelDomain domain) {
        var entity = mapper.toLancamentoVariavelEntity(domain);
        preencherRelacionamentos(domain, entity);
        LancamentoVariavelDomain savedDomain = mapper.toLancamentoVariavelDomain(repository.save(entity));
        savedDomain.setCarteiraDomain(domain.getCarteiraDomain());
        savedDomain.setAtivoDomain(domain.getAtivoDomain());
        return savedDomain;
    }

    private void preencherRelacionamentos(LancamentoVariavelDomain domain, LancamentoVariavelEntity entity) {
        if (domain.getCarteiraDomain() != null) {
            CarteiraEntity carteira = new CarteiraEntity();
            carteira.setId(domain.getCarteiraDomain().getId());
            entity.setCarteira(carteira);
        }

        if (domain.getAtivoDomain() != null) {
            AtivoEntity ativo = new AtivoEntity();
            ativo.setId(domain.getAtivoDomain().getId());
            ativo.setCategoriaEnum(domain.getAtivoDomain().getCategoriaEnum());
            entity.setAtivo(ativo);
        }
    }
}
