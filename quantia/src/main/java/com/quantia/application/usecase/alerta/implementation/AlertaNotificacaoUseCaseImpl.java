package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.application.gateway.CotacaoMercadoGateway;
import com.quantia.application.gateway.NotificacaoAlertaGateway;
import com.quantia.application.gateway.UsuarioGateway;
import com.quantia.application.usecase.alerta.AlertaNotificacaoUseCase;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.CotacaoDomain;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class AlertaNotificacaoUseCaseImpl implements AlertaNotificacaoUseCase {

    private final AlertaUsuarioGateway alertas;

    private final CotacaoMercadoGateway cotacoes;

    private final UsuarioGateway usuarios;

    private final NotificacaoAlertaGateway notificacoes;

    private final long maximoMinutosCotacao;

    public AlertaNotificacaoUseCaseImpl(
            AlertaUsuarioGateway alertas,
            CotacaoMercadoGateway cotacoes,
            UsuarioGateway usuarios,
            NotificacaoAlertaGateway notificacoes,
            @Value("${quantia.alertas.maximo-minutos-cotacao:15}") long maximoMinutosCotacao) {
        this.alertas = alertas;
        this.cotacoes = cotacoes;
        this.usuarios = usuarios;
        this.notificacoes = notificacoes;
        this.maximoMinutosCotacao = maximoMinutosCotacao;
    }

    @Transactional
    @Override
    public void verificar(Long alertaId) {
        verificarInterno(alertaId, null);
    }

    @Transactional
    @Override
    public void verificar(Long alertaId, CotacaoDomain cotacao) {
        if (cotacao == null) {
            throw new IllegalArgumentException("Cotação não informada");
        }
        verificarInterno(alertaId, cotacao);
    }

    private void verificarInterno(Long alertaId, CotacaoDomain cotacaoInformada) {
        AlertaDomain alerta = alertas.buscarParaAlteracao(alertaId).orElse(null);
        if (alerta == null || alerta.getStatus() != StatusAlertaEnum.ATIVO) {
            return;
        }
        var cotacao =
                cotacaoInformada != null
                        ? cotacaoInformada
                        : cotacoes.consultarUltimaPorAtivo(alerta.getAtivo().getId()).orElse(null);
        if (cotacao == null
                || cotacao.getData() == null
                || cotacao.getPreco() == null
                || (cotacaoInformada != null
                        && !alerta.getAtivo().getTicket().equalsIgnoreCase(cotacao.getAtivo()))
                || cotacao.getData()
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime()
                        .isBefore(LocalDateTime.now().minusMinutes(maximoMinutosCotacao))
                || cotacao.getData()
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime()
                        .isAfter(LocalDateTime.now().plusMinutes(1))
                || !atingiu(alerta, cotacao.getPreco())) {
            return;
        }
        var usuario = usuarios.buscarPorId(alerta.getIdUsuario()).orElse(null);
        if (usuario == null || usuario.getIdConversaTelegram() == null) {
            return;
        }
        notificacoes.enfileirar(alertaId, usuario.getIdConversaTelegram(),
                String.format(
                        "Alerta: %s está em R$ %s (preço alvo: R$ %s).",
                        alerta.getAtivo().getTicket(),
                        cotacao.getPreco().toPlainString(),
                        alerta.getPrecoAlvo().toPlainString()));
        alertas.marcarDisparado(alertaId);
    }

    private boolean atingiu(AlertaDomain alerta, BigDecimal preco) {
        int comparacao = preco.compareTo(alerta.getPrecoAlvo());
        return switch (alerta.getCondicao()) {
            case MAIOR -> comparacao > 0;
            case MAIOR_IGUAL -> comparacao >= 0;
            case MENOR -> comparacao < 0;
            case MENOR_IGUAL -> comparacao <= 0;
            case IGUAL -> comparacao == 0;
        };
    }
}
