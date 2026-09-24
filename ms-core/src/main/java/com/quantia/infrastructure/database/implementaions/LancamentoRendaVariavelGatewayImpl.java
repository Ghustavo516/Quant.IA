package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.LancamentoRendaVariavelGateway;
import com.quantia.domain.model.LancamentoVariavelDomain;
import com.quantia.infrastructure.database.entities.AtivoEntity;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;
import com.quantia.infrastructure.database.mappers.LancamentoRendaVariavelEntityMapper;
import com.quantia.infrastructure.database.repository.LancamentoRendaVariavelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoRendaVariavelGatewayImpl implements LancamentoRendaVariavelGateway {

    private final LancamentoRendaVariavelRepository repository;

    private final LancamentoRendaVariavelEntityMapper mapper;

    @Override
    public LancamentoVariavelDomain saveOrUpdateLancamentoRendaVariavel(LancamentoVariavelDomain domain) {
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
