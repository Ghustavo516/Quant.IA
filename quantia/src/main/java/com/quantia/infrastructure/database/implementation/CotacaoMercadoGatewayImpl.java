package com.quantia.infrastructure.database.implementation;

import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.infrastructure.database.entities.CotacaoMercadoEntity;
import com.quantia.infrastructure.database.mappers.CotacaoEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import com.quantia.infrastructure.database.repository.CotacaoMercadoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CotacaoMercadoGatewayImpl implements CotacaoMercadoGateway {

    private final CotacaoMercadoRepository repository;

    private final AtivoMercadoRepository ativoRepository;

    private final CotacaoEntityMapper mapper;

    public CotacaoMercadoGatewayImpl(CotacaoMercadoRepository repository, AtivoMercadoRepository ativoRepository,
            CotacaoEntityMapper mapper) {
        this.repository = repository;
        this.ativoRepository = ativoRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CotacaoDomain> consultarUltima(String ticket) {
        return repository.findFirstByAtivoCodigoIgnoreCaseOrderByDataDescIdDesc(ticket).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public CotacaoDomain registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte) {

        return registrar(ticket, preco, data, fonte, "BRL");
    }

    @Override
    @Transactional
    public CotacaoDomain registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte, String moeda) {
        var ativo = ativoRepository.findByCodigoIgnoreCase(ticket)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
        var existente = repository.findFirstByAtivoIdAndDataAndFonteAndPrecoAndMoeda(ativo.getId(), data, fonte, preco, moeda);
        if (existente.isPresent()) {
            return mapper.toDomain(existente.get());
        }
        CotacaoMercadoEntity entity = new CotacaoMercadoEntity();
        entity.setAtivo(ativo);
        entity.setPreco(preco);
        entity.setData(data);
        entity.setFonte(fonte);
        entity.setMoeda(moeda);
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CotacaoDomain> consultarUltimaPorAtivo(Long ativoId) {
        return repository.findFirstByAtivoIdOrderByDataDescIdDesc(ativoId).map(mapper::toDomain);
    }
}
