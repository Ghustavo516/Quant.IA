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

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class AlertaNotificacaoUseCaseImpl implements AlertaNotificacaoUseCase {

    private final AlertaUsuarioGateway alertas;

    private final CotacaoMercadoGateway cotacoes;

    private final UsuarioGateway usuarios;

    private final NotificacaoAlertaGateway notificacoes;

    private final long maximoMinutosCotacao;

    public AlertaNotificacaoUseCaseImpl(AlertaUsuarioGateway alertas,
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
        var alerta = buscarAlertaAtivo(alertaId);
        if (alerta == null) {
            return;
        }

        var cotacao = cotacoes.consultarUltimaPorAtivo(alerta.getAtivo().getId()).orElse(null);
        notificarSeAtingiu(alertaId, alerta, cotacao);
    }

    @Transactional
    @Override
    public void verificar(Long alertaId, CotacaoDomain cotacao) {
        if (cotacao == null) {
            throw new IllegalArgumentException("Cotação não informada");
        }

        var alerta = buscarAlertaAtivo(alertaId);
        if (alerta == null || !alerta.getAtivo().getTicket().equalsIgnoreCase(cotacao.getAtivo())) {
            return;
        }

        notificarSeAtingiu(alertaId, alerta, cotacao);
    }

    private AlertaDomain buscarAlertaAtivo(Long alertaId) {
        var resultado = alertas.buscarParaAlteracao(alertaId);
        return resultado.filter(alerta -> alerta.getStatus() == StatusAlertaEnum.ATIVO).orElse(null);
    }

    private void notificarSeAtingiu(Long alertaId, AlertaDomain alerta, CotacaoDomain cotacao) {
        if (!cotacaoValida(cotacao)) {
            return;
        }
        if (!alerta.getCondicao().atingida(cotacao.getPreco(), alerta.getPrecoAlvo())) {
            return;
        }

        var usuario = usuarios.buscarPorId(alerta.getIdUsuario()).orElse(null);
        if (usuario == null || usuario.getIdConversaTelegram() == null) {
            return;
        }

        String ticket = alerta.getAtivo().getTicket();
        String preco = cotacao.getPreco().toPlainString();
        String alvo = alerta.getPrecoAlvo().toPlainString();
        String mensagem = "Alerta: %s está em R$ %s (preço alvo: R$ %s).".formatted(ticket, preco, alvo);
        notificacoes.enfileirar(alertaId, usuario.getIdConversaTelegram(), mensagem);
        alertas.marcarDisparado(alertaId);
    }

    private boolean cotacaoValida(CotacaoDomain cotacao) {
        if (cotacao == null
                || cotacao.getData() == null
                || cotacao.getPreco() == null) {
            return false;
        }

        Instant agora = Instant.now();
        Instant data = cotacao.getData().toInstant();
        Instant maisAntiga = agora.minus(maximoMinutosCotacao, ChronoUnit.MINUTES);
        Instant maisRecente = agora.plus(1, ChronoUnit.MINUTES);
        return !data.isBefore(maisAntiga) && !data.isAfter(maisRecente);
    }
}
