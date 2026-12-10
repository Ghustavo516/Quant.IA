package com.quantia.infrastructure.ai;

import java.util.HashSet;
import java.util.Set;

/** Registro local a uma única solicitação, nunca compartilhado entre conversas. */
public class RegistroFerramentas {

    private final Set<String> executadas = new HashSet<>();

    public void registrar(String nome) {
        executadas.add(nome);
    }

    public boolean algumaExecutada(Set<String> nomes) {
        return nomes.stream().anyMatch(executadas::contains);
    }
}
