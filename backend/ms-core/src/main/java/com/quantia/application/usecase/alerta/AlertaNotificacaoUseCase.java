package com.quantia.application.usecase.alerta;

import com.quantia.application.port.output.MessageSenderPort;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepository;
import com.quantia.infrastructure.database.repository.CotacaoMercadoRepository;
import com.quantia.infrastructure.database.repository.UsuarioTelegramRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@ConditionalOnProperty(name = "telegram.enabled", havingValue = "true")
public class AlertaNotificacaoUseCase {

    private final AlertaUsuarioRepository alertas;
    private final CotacaoMercadoRepository cotacoes;
    private final UsuarioTelegramRepository usuarios;
    private final MessageSenderPort sender;
    private final long maximoMinutosCotacao;

    public AlertaNotificacaoUseCase(AlertaUsuarioRepository alertas, CotacaoMercadoRepository cotacoes,
                                   UsuarioTelegramRepository usuarios, MessageSenderPort sender,
                                   @Value("${quantia.alertas.maximo-minutos-cotacao:15}") long maximoMinutosCotacao) {
        this.alertas = alertas;
        this.cotacoes = cotacoes;
        this.usuarios = usuarios;
        this.sender = sender;
        this.maximoMinutosCotacao = maximoMinutosCotacao;
    }

    @Transactional
    public void verificar(Long alertaId) {
        AlertaUsuarioEntity alerta = alertas.buscarParaAlteracao(alertaId).orElse(null);
        if (alerta == null || alerta.getStatus() != StatusAlertaEnum.ATIVO) {
            return;
        }
        var cotacao = cotacoes.findFirstByAtivoIdOrderByDataDescIdDesc(alerta.getAtivo().getId()).orElse(null);
        if (cotacao == null || cotacao.getData().isBefore(LocalDateTime.now().minusMinutes(maximoMinutosCotacao))
                || cotacao.getData().isAfter(LocalDateTime.now().plusMinutes(1))
                || !atingiu(alerta, cotacao.getPreco())) {
            return;
        }
        var usuario = usuarios.buscarParaAlteracao(alerta.getIdUsuario()).orElse(null);
        if (usuario == null || usuario.getIdConversaTelegram() == null) {
            return;
        }
        sender.sendMessage(usuario.getIdConversaTelegram(), String.format(
                "Alerta: %s está em R$ %s (preço alvo: R$ %s).",
                alerta.getAtivo().getCodigo(),
                cotacao.getPreco().toPlainString(),
                alerta.getPrecoAlvo().toPlainString()));
        alerta.setStatus(StatusAlertaEnum.DISPARADO);
        alertas.save(alerta);
    }

    private boolean atingiu(AlertaUsuarioEntity alerta, BigDecimal preco) {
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
