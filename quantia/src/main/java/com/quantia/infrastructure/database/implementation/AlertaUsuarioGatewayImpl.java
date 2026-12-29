package com.quantia.infrastructure.database.implementation;

import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.mappers.AlertaEntityMapper;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AlertaUsuarioGatewayImpl implements AlertaUsuarioGateway {

    private final AlertaUsuarioRepository repository;

    private final AtivoMercadoRepository ativoRepository;

    private final AlertaEntityMapper mapper;

    public AlertaUsuarioGatewayImpl(AlertaUsuarioRepository repository, AtivoMercadoRepository ativoRepository,
            AlertaEntityMapper mapper) {
        this.repository = repository;
        this.ativoRepository = ativoRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertaDomain> listar(Long usuarioId) {
        return repository.findByIdUsuario(usuarioId).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public AlertaDomain criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo) {
        return criar(usuarioId, ticket, condicao, precoAlvo, null, "BRL");
    }

    @Override
    @Transactional
    public AlertaDomain criar(Long usuarioId, String ticket, TipoCondicaoAlertaEnum condicao, BigDecimal precoAlvo,
            BigDecimal precoMaximo, String moeda) {
        AtivoMercadoEntity ativo = ativoRepository.findByCodigoIgnoreCase(ticket)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));

        AlertaUsuarioEntity entity = new AlertaUsuarioEntity();
        entity.setIdUsuario(usuarioId);
        entity.setAtivo(ativo);
        entity.setCondicao(condicao);
        entity.setPrecoAlvo(precoAlvo);
        entity.setPrecoMaximo(precoMaximo);
        entity.setMoeda(moeda);
        entity.setStatus(StatusAlertaEnum.ATIVO);
        entity.setDataCriacao(LocalDateTime.now());
        return mapper.toDomain(repository.save(entity));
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

    @Override
    public Optional<AlertaDomain> buscarParaAlteracao(Long id) {
        return repository.buscarParaAlteracao(id).map(mapper::toDomain);
    }

    @Override
    public void marcarDisparado(Long id) {
        AlertaUsuarioEntity entity = repository.buscarParaAlteracao(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta não encontrado"));
        entity.setStatus(StatusAlertaEnum.DISPARADO);
        repository.save(entity);
    }
}
