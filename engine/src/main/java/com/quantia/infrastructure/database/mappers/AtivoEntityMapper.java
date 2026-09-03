package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.database.entities.AtivoEntity;
import com.quantia.infrastructure.database.entities.AtivoRendaFixaEntity;
import com.quantia.infrastructure.database.entities.AtivoVariavelEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AtivoEntityMapper {

    private final AtivoRendaVariavelEntityMapper ativoRendaVariavelEntityMapper;
    private final AtivoRendaFixaEntityMapper ativoRendaFixaEntityMapper;

    public AtivoEntityMapper(
            AtivoRendaVariavelEntityMapper ativoRendaVariavelEntityMapper,
            AtivoRendaFixaEntityMapper ativoRendaFixaEntityMapper
    ) {
        this.ativoRendaVariavelEntityMapper = ativoRendaVariavelEntityMapper;
        this.ativoRendaFixaEntityMapper = ativoRendaFixaEntityMapper;
    }

    public AtivoEntity toAtivotEntity(AtivoDomain domain) {
        if (domain == null) {
            return null;
        }
        if (domain instanceof AtivoVariavelDomain ativoVariavelDomain) {
            return ativoRendaVariavelEntityMapper.toAtivoRendaVariavelEntity(ativoVariavelDomain);
        }
        if (domain instanceof AtivoRendaFixaDomain ativoRendaFixaDomain) {
            return ativoRendaFixaEntityMapper.toAtivoRendaFixaEntity(ativoRendaFixaDomain);
        }
        throw new IllegalArgumentException("Tipo de ativo nao suportado: " + domain.getClass().getName());
    }

    public AtivoDomain toAtivoDomain(AtivoEntity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof AtivoVariavelEntity ativoVariavelEntity) {
            return ativoRendaVariavelEntityMapper.toAtivoRendaVariavelDomain(ativoVariavelEntity);
        }
        if (entity instanceof AtivoRendaFixaEntity ativoRendaFixaEntity) {
            return ativoRendaFixaEntityMapper.toAtivoRendaFixaDomain(ativoRendaFixaEntity);
        }
        throw new IllegalArgumentException("Tipo de ativo entity nao suportado: " + entity.getClass().getName());
    }

    public List<AtivoDomain> listToAtivoDomain(List<AtivoEntity> entities) {
        return entities == null ? List.of() : entities.stream().map(this::toAtivoDomain).toList();
    }
}
