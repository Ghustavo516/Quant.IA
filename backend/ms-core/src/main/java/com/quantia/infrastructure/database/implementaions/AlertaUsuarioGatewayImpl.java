package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.Alerta;
import com.quantia.domain.model.AtivoVariavel;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class AlertaUsuarioGatewayImpl implements AlertaUsuarioGateway {

    private final AlertaUsuarioRepository repository;
    private final AtivoMercadoRepository ativoRepository;

    public AlertaUsuarioGatewayImpl(AlertaUsuarioRepository repository, AtivoMercadoRepository ativoRepository) {
        this.repository = repository;
        this.ativoRepository = ativoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Alerta> listar(Long usuarioId) {
        return repository.findByIdUsuario(usuarioId).stream().map(this::paraDomain).toList();
    }

    @Override
    @Transactional
    public Alerta criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo) {
        AtivoMercadoEntity ativo = ativoRepository.findByCodigoIgnoreCase(ticket)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
        AlertaUsuarioEntity entity = new AlertaUsuarioEntity();
        entity.setIdUsuario(usuarioId);
        entity.setAtivo(ativo);
        entity.setCondicao(condicao);
        entity.setPrecoAlvo(precoAlvo);
        entity.setStatus(StatusAlertaEnum.ATIVO);
        entity.setDataCriacao(LocalDateTime.now());
        return paraDomain(repository.save(entity));
    }

    @Override
    @Transactional
    public void cancelar(Long usuarioId, Long alertaId) {
        AlertaUsuarioEntity entity = repository.findByIdAndIdUsuario(alertaId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta não encontrado"));
        if (entity.getStatus() != StatusAlertaEnum.ATIVO) {
            throw new BadRequestException("Somente alertas ativos podem ser cancelados");
        }
        entity.setStatus(StatusAlertaEnum.CANCELADO);
        repository.save(entity);
    }

    private Alerta paraDomain(AlertaUsuarioEntity entity) {
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setId(entity.getAtivo().getId());
        ativo.setTicket(entity.getAtivo().getCodigo());
        ativo.setNome(entity.getAtivo().getNome());
        ativo.setTipo(entity.getAtivo().getTipoVariavelEnum());
        Alerta alerta = new Alerta();
        alerta.setId(entity.getId());
        alerta.setIdUsuario(entity.getIdUsuario());
        alerta.setAtivo(ativo);
        alerta.setCondicao(entity.getCondicao());
        alerta.setPrecoAlvo(entity.getPrecoAlvo());
        alerta.setStatus(entity.getStatus());
        alerta.setDataCriacao(Date.from(entity.getDataCriacao().atZone(ZoneId.systemDefault()).toInstant()));
        return alerta;
    }
}
