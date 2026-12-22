package com.quantia.infrastructure.database.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.AbstractList;
import java.util.HashSet;

class EntidadesJpaTest {

    @Test
    void metodosDeObjetoNaoPercorremAssociacoesLazy() {
        var carteira = new CarteiraEntity();
        carteira.setPosicoes(
                new AbstractList<>() {
                    @Override
                    public AtivoPosicaoEntity get(int index) {
                        throw new AssertionError("Associação lazy foi acessada");
                    }

                    @Override
                    public int size() {
                        throw new AssertionError("Associação lazy foi acessada");
                    }
                });
        var lancamento = new LancamentoVariavelEntity();
        lancamento.setCarteira(carteira);
        assertDoesNotThrow(
                () -> {
                    carteira.toString();
                    carteira.hashCode();
                    lancamento.toString();
                    lancamento.hashCode();
                });
    }

    @Test
    void lancamentosDistintosNaoSaoIguaisApenasPorQuantidadeEPreco() {
        var primeiro = new LancamentoVariavelEntity();
        primeiro.setId(1L);
        primeiro.setQuantidade(BigDecimal.ONE);
        primeiro.setPrecoUnitario(BigDecimal.TEN);
        var segundo = new LancamentoVariavelEntity();
        segundo.setId(2L);
        segundo.setQuantidade(BigDecimal.ONE);
        segundo.setPrecoUnitario(BigDecimal.TEN);
        assertNotEquals(primeiro, segundo);

        var registros = new HashSet<LancamentoVariavelEntity>();
        registros.add(primeiro);
        primeiro.setQuantidade(BigDecimal.TEN);
        assertTrue(registros.contains(primeiro));
    }
}
