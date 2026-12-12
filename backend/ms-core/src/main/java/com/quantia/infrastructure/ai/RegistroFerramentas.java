package com.quantia.infrastructure.ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro local a uma única solicitação; chamada e sucesso são informações diferentes.
 */
public class RegistroFerramentas {

    private int chamadas;

    private final int limiteChamadas;

    private final Map<String, Integer> repeticoes = new HashMap<>();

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

    public synchronized void resultado(ResultadoFerramenta resultado) {
        resultados.add(resultado);
    }

    public synchronized List<ResultadoFerramenta> resultados() {
        return List.copyOf(resultados);
    }
}
