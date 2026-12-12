package com.quantia.infrastructure.tasks;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OperacaoExecutadaRepository extends JpaRepository<OperacaoExecutada, Long> {
    Optional<OperacaoExecutada> findByAtualizacaoAndChave(String atualizacao, String chave);

    List<OperacaoExecutada> findByAtualizacaoOrderByIdAsc(String atualizacao);
}
