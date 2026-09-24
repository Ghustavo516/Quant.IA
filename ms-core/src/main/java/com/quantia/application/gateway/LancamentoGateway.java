package com.quantia.application.gateway;

import com.quantia.domain.model.LancamentoDomain;

import java.util.List;
import java.util.Optional;

public interface LancamentoGateway {

    Optional<LancamentoDomain> getLancamentoById(Long idLancamento);

    List<LancamentoDomain> getAllLancamentosByCarteiraId(Long idCarteira);

    void deleteLancamento(LancamentoDomain domain);
}
