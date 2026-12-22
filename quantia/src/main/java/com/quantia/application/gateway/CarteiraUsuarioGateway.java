package com.quantia.application.gateway;

import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.AtivoLancamentoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.CarteiraPosicoesDomain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CarteiraUsuarioGateway {

    List<CarteiraDomain> listar(Long usuarioId);

    List<CarteiraDomain> listarResumo(Long usuarioId);

    Optional<CarteiraDomain> buscar(Long usuarioId, Long carteiraId);

    Optional<CarteiraPosicoesDomain> consultarPosicoes(Long usuarioId, Long carteiraId);

    List<AtivoLancamentoVariavelDomain> listarLancamentos(Long usuarioId, Long carteiraId,
                                                          String ticket, int pagina, int tamanho);

    CarteiraDomain criar(Long usuarioId, String nome);

    CarteiraDomain renomear(Long usuarioId, Long carteiraId, String nome);

    void excluir(Long usuarioId, Long carteiraId);

    void registrarLancamento(Long usuarioId, Long carteiraId, String ticket, TipoOperacaoEnum tipo,
                             int quantidade, BigDecimal precoUnitario, LocalDateTime data);
}
