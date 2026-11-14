package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.AtivoMercadoGateway;
import com.quantia.domain.model.AtivoVariavel;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AtivoMercadoGatewayImpl implements AtivoMercadoGateway {

    private final AtivoMercadoRepository repository;

    public AtivoMercadoGatewayImpl(AtivoMercadoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AtivoVariavel> listar() {
        return repository.findAll().stream().map(this::paraDomain).toList();
    }

    @Override
    public Optional<AtivoVariavel> buscarPorTicket(String ticket) {
        return repository.findByCodigoIgnoreCase(ticket).map(this::paraDomain);
    }

    @Override
    public AtivoVariavel salvar(AtivoVariavel ativo) {
        AtivoMercadoEntity entity = new AtivoMercadoEntity();
        entity.setCodigo(ativo.getTicket());
        entity.setNome(ativo.getNome());
        entity.setTipoVariavelEnum(ativo.getTipo());
        return paraDomain(repository.save(entity));
    }

    private AtivoVariavel paraDomain(AtivoMercadoEntity entity) {
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setId(entity.getId());
        ativo.setTicket(entity.getCodigo());
        ativo.setNome(entity.getNome());
        ativo.setTipo(entity.getTipoVariavelEnum());
        return ativo;
    }
}
