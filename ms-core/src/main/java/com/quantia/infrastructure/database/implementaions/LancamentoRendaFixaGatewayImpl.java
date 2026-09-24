package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.LancamentoRendaFixaGateway;
import com.quantia.domain.model.LancamentoRendaFixaDomain;
import com.quantia.infrastructure.database.entities.AtivoEntity;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.entities.LancamentoRendaFixaEntity;
import com.quantia.infrastructure.database.mappers.LancamentoRendaFixaEntityMapper;
import com.quantia.infrastructure.database.repository.LancamentoRendaFixaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoRendaFixaGatewayImpl implements LancamentoRendaFixaGateway {

    private final LancamentoRendaFixaRepository repository;

    private final LancamentoRendaFixaEntityMapper mapper;

    @Override
    public LancamentoRendaFixaDomain saveOrUpdateLancamentoRendaFixa(LancamentoRendaFixaDomain domain) {
        var entity = mapper.toLancamentoRendaFixaEntity(domain);
        preencherRelacionamentos(domain, entity);
        LancamentoRendaFixaDomain savedDomain = mapper.toLancamentoRendaFixaDomain(repository.save(entity));
        savedDomain.setCarteiraDomain(domain.getCarteiraDomain());
        savedDomain.setAtivoDomain(domain.getAtivoDomain());
        return savedDomain;
    }

    private void preencherRelacionamentos(LancamentoRendaFixaDomain domain, LancamentoRendaFixaEntity entity) {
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
