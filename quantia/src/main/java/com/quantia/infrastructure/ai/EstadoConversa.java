package com.quantia.infrastructure.ai;

import com.quantia.domain.enums.TipoOperacaoEnum;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fatos transitórios da conversa; a propriedade dos recursos continua validada no serviço.
 */
public class EstadoConversa {

    public enum Pendente {
        NENHUMA, NOME_CARTEIRA, LANCAMENTO
    }

    private Pendente pendente = Pendente.NENHUMA;

    private Long carteiraId;

    private String nomeCarteira;

    private String ticket;

    private TipoOperacaoEnum tipo;

    private Integer quantidade;

    private BigDecimal preco;

    private LocalDateTime data;

    public synchronized Pendente pendente() {
        return pendente;
    }

    public synchronized void aguardarNome() {
        pendente = Pendente.NOME_CARTEIRA;
    }

    public synchronized void aguardarLancamento() {
        pendente = Pendente.LANCAMENTO;
    }

    public synchronized void concluir() {
        pendente = Pendente.NENHUMA;
        tipo = null;
        quantidade = null;
        preco = null;
        data = null;
    }

    public synchronized Long carteiraId() {
        return carteiraId;
    }

    public synchronized String ticket() {
        return ticket;
    }

    public synchronized void carteira(Long id, String nome) {
        carteiraId = id;
        nomeCarteira = nome;
    }

    public synchronized void ticket(String valor) {
        if (valor != null) {
            ticket = valor;
        }
    }

    public synchronized TipoOperacaoEnum tipo() {
        return tipo;
    }

    public synchronized Integer quantidade() {
        return quantidade;
    }

    public synchronized BigDecimal preco() {
        return preco;
    }

    public synchronized LocalDateTime data() {
        return data;
    }

    public synchronized void lancamento(TipoOperacaoEnum tipo, Integer quantidade, BigDecimal preco, LocalDateTime data) {
        if (tipo != null) {
            this.tipo = tipo;
        }
        if (quantidade != null) {
            this.quantidade = quantidade;
        }
        if (preco != null) {
            this.preco = preco;
        }
        if (data != null) {
            this.data = data;
        }
        aguardarLancamento();
    }

    public synchronized String contexto() {
        if (pendente == Pendente.NENHUMA && carteiraId == null && nomeCarteira == null && ticket == null) {
            return "";
        }
        return "Pendência: " + pendente + ". Carteira: " + carteiraId + " (" + nomeCarteira + "). Ticker: " + ticket
                + (pendente == Pendente.LANCAMENTO
                ? ". Operação: " + tipo + ", quantidade: " + quantidade + ", preço: " + preco + ", data: " + data
                : "") + ". Campos nulos estão em aberto.";
    }
}
