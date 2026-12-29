package com.quantia.application.model;

import com.quantia.application.enums.PendenciaConversaEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.AtivoEncontradoDomain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Fatos transitórios da conversa; a propriedade dos recursos continua validada
 * no serviço.
 */
public class EstadoConversa {

    private PendenciaConversaEnum pendente = PendenciaConversaEnum.NENHUMA;

    private Long carteiraId;

    private String nomeCarteira;

    private String ticket;

    private String ticketMercado;

    private String termoMercado;

    private String consultaMercado;

    private String dataMercado;

    private String bolsaMercado;

    private List<AtivoEncontradoDomain> opcoesAtivos = List.of();

    private TipoOperacaoEnum tipo;

    private Integer quantidade;

    private BigDecimal preco;

    private LocalDateTime data;

    public synchronized PendenciaConversaEnum pendente() {
        return pendente;
    }

    public synchronized void aguardarNome() {
        pendente = PendenciaConversaEnum.NOME_CARTEIRA;
    }

    public synchronized void aguardarLancamento() {
        pendente = PendenciaConversaEnum.LANCAMENTO;
    }

    public synchronized void concluir() {
        pendente = PendenciaConversaEnum.NENHUMA;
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

    public synchronized String ticketMercado() {
        return ticketMercado;
    }

    public synchronized void ticketMercado(String valor) {
        ticketMercado = valor;
        opcoesAtivos = List.of();
    }

    public synchronized String termoMercado() {
        return termoMercado;
    }

    public synchronized void termoMercado(String valor) {
        termoMercado = valor;
    }

    public synchronized void consultaMercado(String tipo, String data) {
        consultaMercado = tipo;
        dataMercado = data;
    }

    public synchronized String consultaMercado() {
        return consultaMercado;
    }

    public synchronized String dataMercado() {
        return dataMercado;
    }

    public synchronized String bolsaMercado() {
        return bolsaMercado;
    }

    public synchronized void bolsaMercado(String valor) {
        bolsaMercado = valor;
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

    public synchronized void opcoesAtivos(List<AtivoEncontradoDomain> ativos) {
        opcoesAtivos = ativos.stream().limit(5).toList();
        ticketMercado = ativos.size() == 1 ? ativos.getFirst().ticket() : null;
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

    public synchronized void lancamento(TipoOperacaoEnum tipo, Integer quantidade, BigDecimal preco,
            LocalDateTime data) {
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
        if (pendente == PendenciaConversaEnum.NENHUMA && carteiraId == null && nomeCarteira == null
                && ticket == null && ticketMercado == null && termoMercado == null && opcoesAtivos.isEmpty()) {
            return "";
        }
        String contexto = "Pendência: %s. Carteira: %s (%s). Ticker do lançamento: %s".formatted(pendente, carteiraId, nomeCarteira, ticket);
        if (pendente == PendenciaConversaEnum.LANCAMENTO) {
            contexto += ". Operação: %s, quantidade: %s, preço: %s, data: %s".formatted(tipo, quantidade, preco, data);
        }
        contexto += ". Campos nulos estão em aberto.";
        contexto += "\nPesquisa de mercado: %s. Ativo de mercado selecionado: %s."
                .formatted(termoMercado, ticketMercado);
        if (!opcoesAtivos.isEmpty()) {
            String opcoes = opcoesAtivos.stream().map(ativo -> ativo.ticket() + " (" + ativo.nome() + ")")
                    .collect(Collectors.joining(", "));
            contexto += "\nAtivos encontrados nas fontes de mercado: " + opcoes + ".";
        }
        return contexto;
    }
}
