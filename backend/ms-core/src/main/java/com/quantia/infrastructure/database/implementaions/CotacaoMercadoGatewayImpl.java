package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavel;
import com.quantia.domain.model.Cotacao;
import com.quantia.infrastructure.database.entities.CotacaoMercadoEntity;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import com.quantia.infrastructure.database.repository.CotacaoMercadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

@Service
public class CotacaoMercadoGatewayImpl implements CotacaoMercadoGateway {

    private final CotacaoMercadoRepository repository;
    private final AtivoMercadoRepository ativoRepository;

    public CotacaoMercadoGatewayImpl(CotacaoMercadoRepository repository, AtivoMercadoRepository ativoRepository) {
        this.repository = repository;
        this.ativoRepository = ativoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cotacao> consultarUltima(String ticket) {
        return repository.findFirstByAtivoCodigoIgnoreCaseOrderByDataDescIdDesc(ticket).map(this::paraDomain);
    }

    @Override
    @Transactional
    public Cotacao registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte) {
        var ativo = ativoRepository.findByCodigoIgnoreCase(ticket)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
        var existente = repository.findFirstByAtivoIdAndDataAndFonteAndPreco(ativo.getId(), data, fonte, preco);
        if (existente.isPresent()) {
            return paraDomain(existente.get());
        }
        CotacaoMercadoEntity entity = new CotacaoMercadoEntity();
        entity.setAtivo(ativo);
        entity.setPreco(preco);
        entity.setData(data);
        entity.setFonte(fonte);
        return paraDomain(repository.save(entity));
    }

    private Cotacao paraDomain(CotacaoMercadoEntity entity) {
        AtivoVariavel ativo = new AtivoVariavel();
        ativo.setId(entity.getAtivo().getId());
        ativo.setTicket(entity.getAtivo().getCodigo());
        ativo.setNome(entity.getAtivo().getNome());
        ativo.setTipo(entity.getAtivo().getTipoVariavelEnum());
        Cotacao cotacao = new Cotacao();
        cotacao.setId(entity.getId());
        cotacao.setAtivo(ativo);
        cotacao.setPreco(entity.getPreco());
        cotacao.setData(Date.from(entity.getData().atZone(ZoneId.systemDefault()).toInstant()));
        cotacao.setFonte(entity.getFonte());
        return cotacao;
    }
}
