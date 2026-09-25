package com.quantia.application.gateway;

import com.quantia.domain.model.CotacaoDomain;

import java.util.List;
import java.util.Optional;

public interface CotacaoGateway {

    Optional<CotacaoDomain> getCotacaoById(Long idCotacao);

    List<CotacaoDomain> getAllCotacoesByAtivoId(Long idAtivo);

    CotacaoDomain saveOrUpdateCotacao(CotacaoDomain domain);

    void deleteCotacao(CotacaoDomain domain);
}
