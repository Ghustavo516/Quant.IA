package com.quantia.application.usecase.carteira;

import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.CarteiraDomain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface CarteiraUsuarioUseCase {

    List<CarteiraDomain> listar(Long usuarioId);

    List<CarteiraDomain> listarResumo(Long usuarioId);

    CarteiraDomain buscar(Long usuarioId, Long carteiraId);

    CarteiraDomain criar(Long usuarioId, String nome);

    CarteiraDomain renomear(Long usuarioId, Long carteiraId, String nome);

    void excluir(Long usuarioId, Long carteiraId);

    void registrarLancamento(Long usuarioId, Long carteiraId, String ticket, TipoOperacaoEnum tipo,
                             Integer quantidade, BigDecimal precoUnitario, LocalDateTime data);
}
