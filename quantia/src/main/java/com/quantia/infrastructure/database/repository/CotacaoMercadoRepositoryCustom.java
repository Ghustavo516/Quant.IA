package com.quantia.infrastructure.database.repository;

import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface CotacaoMercadoRepositoryCustom {

    List<Long> buscarHistoricoExpirado(LocalDateTime limite, Pageable pagina);
}
