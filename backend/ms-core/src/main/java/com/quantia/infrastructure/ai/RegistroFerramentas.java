package com.quantia.infrastructure.ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Registro local a uma única solicitação; chamada e sucesso são informações diferentes.
 */
public class RegistroFerramentas {

    private int chamadas;

    private final int limiteChamadas;

    private final Map<String, Integer> repeticoes = new HashMap<>();

    private final Set<String> executadas = new HashSet<>();

    private final List<ResultadoFerramenta> resultados = new ArrayList<>();

    public RegistroFerramentas() {
        this(6);
    }

    public RegistroFerramentas(int limiteChamadas) {
        this.limiteChamadas = limiteChamadas;
    }

    public synchronized void antesDaChamada(String nome, String argumentos) {
        int repeticao = repeticoes.merge(nome + ":" + argumentos, 1, Integer::sum);
        if (++chamadas > limiteChamadas || repeticao > 2) {
            throw new IllegalStateException("Limite de ferramentas atingido nesta mensagem");
        }
    }

    public synchronized void registrar(String nome) {
        executadas.add(nome);
    }

    public synchronized void resultado(ResultadoFerramenta resultado) {
        resultados.add(resultado);
        registrar(resultado.ferramenta());
    }

    public synchronized boolean algumaExecutada(Set<String> nomes) {
        return nomes.stream().anyMatch(executadas::contains);
    }

    public synchronized boolean algumSucesso(Set<String> nomes) {
        return resultados.stream().anyMatch(resultado -> nomes.contains(resultado.ferramenta())
                && resultado.status() == ResultadoFerramenta.Status.SUCESSO);
    }

    public synchronized List<ResultadoFerramenta> resultados() {
        return List.copyOf(resultados);
    }
}
