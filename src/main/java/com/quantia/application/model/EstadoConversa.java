package com.quantia.application.model;

import com.quantia.application.enums.PendenciaConversaEnum;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.AtivoEncontradoDomain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Guarda as seleções e os dados pendentes de uma conversa.
 */
public class EstadoConversa {

    private static final int LIMITE_OPCOES_ATIVOS = 5;

    private PendenciaConversaEnum pendente = PendenciaConversaEnum.NENHUMA;

    private Long carteiraId;

    private String nomeCarteira;

    private String ticket;

    private List<AtivoEncontradoDomain> opcoesAtivos = List.of();

    private RascunhoLancamento rascunho = RascunhoLancamento.VAZIO;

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
        rascunho = RascunhoLancamento.VAZIO;
    }

    public synchronized Long carteiraId() {
        return carteiraId;
    }

    public synchronized void carteira(Long id, String nome) {
        carteiraId = id;
        nomeCarteira = nome;
    }

    public synchronized String ticket() {
        return ticket;
    }

    public synchronized void ticket(String valor) {
        if (valor != null) {
            ticket = valor;
            opcoesAtivos = List.of();
        }
    }

    public synchronized void opcoesAtivos(List<AtivoEncontradoDomain> ativos) {
        opcoesAtivos = ativos.stream().limit(LIMITE_OPCOES_ATIVOS).toList();
        ticket = ativos.size() == 1 ? ativos.getFirst().ticket() : null;
    }

    public synchronized TipoOperacaoEnum tipo() {
        return rascunho.tipo();
    }

    public synchronized Integer quantidade() {
        return rascunho.quantidade();
    }

    public synchronized BigDecimal preco() {
        return rascunho.preco();
    }

    public synchronized LocalDateTime data() {
        return rascunho.data();
    }

    public synchronized void lancamento(TipoOperacaoEnum tipo, Integer quantidade,
                                        BigDecimal preco, LocalDateTime data) {
        rascunho = new RascunhoLancamento(
            tipo == null ? rascunho.tipo() : tipo,
            quantidade == null ? rascunho.quantidade() : quantidade,
            preco == null ? rascunho.preco() : preco,
            data == null ? rascunho.data() : data);
        aguardarLancamento();
    }

    public synchronized String contexto() {
        if (!temContexto()) {
            return "";
        }

        String resumo = "Pendência: %s. Carteira: %s (%s). Ticker: %s".formatted(pendente, carteiraId, nomeCarteira, ticket);
        if (pendente == PendenciaConversaEnum.LANCAMENTO) {
            resumo += ". Operação: %s, quantidade: %s, preço: %s, data: %s".formatted(
                rascunho.tipo(), rascunho.quantidade(), rascunho.preco(), rascunho.data());
        }
        resumo += ". Campos nulos estão em aberto.";

        if (opcoesAtivos.isEmpty()) {
            return resumo;
        }

        String opcoes = opcoesAtivos.stream()
                .map(ativo -> ativo.ticket() + " (" + ativo.nome() + ")")
                .collect(Collectors.joining(", "));
        return resumo + "\nAtivos encontrados pela Brapi: " + opcoes + ".";
    }

    private boolean temContexto() {
        return pendente != PendenciaConversaEnum.NENHUMA
                || carteiraId != null || nomeCarteira != null
                || ticket != null || !opcoesAtivos.isEmpty();
    }

    private record RascunhoLancamento(TipoOperacaoEnum tipo, Integer quantidade, BigDecimal preco, LocalDateTime data) {
        private static final RascunhoLancamento VAZIO = new RascunhoLancamento(null, null, null, null);
    }
}
