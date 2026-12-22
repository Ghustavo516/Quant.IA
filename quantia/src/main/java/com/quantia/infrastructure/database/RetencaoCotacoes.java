package com.quantia.infrastructure.database;

import com.quantia.infrastructure.database.repository.CotacaoMercadoRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Opt-in: remove histórico antigo em pequenos lotes e preserva a última cotação de cada ativo. */
@Component
public class RetencaoCotacoes {

    private final CotacaoMercadoRepository repository;

    private final int dias;

    public RetencaoCotacoes(
            CotacaoMercadoRepository repository,
            @Value("${quantia.cotacoes.retencao-dias:0}") int dias) {
        if (dias < 0) {
            throw new IllegalArgumentException("Retenção de cotações inválida");
        }
        this.repository = repository;
        this.dias = dias;
    }

    @Scheduled(fixedDelay = 3_600_000, initialDelay = 3_600_000)
    @Transactional
    public void limpar() {
        if (dias == 0) {
            return;
        }
        var ids =
                repository.buscarHistoricoExpirado(
                        LocalDateTime.now().minusDays(dias), PageRequest.of(0, 500));
        if (!ids.isEmpty()) {
            repository.deleteAllByIdInBatch(ids);
        }
    }
}
