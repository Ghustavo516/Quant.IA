package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CotacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CotacaoRepository extends JpaRepository<CotacaoEntity, Long> {

    @Query("select c from CotacaoEntity c where c.ativoVariavel.id = :idAtivo")
    List<CotacaoEntity> buscarPorAtivo(@Param("idAtivo") Long idAtivo);

    @Query("select case when count(c) > 0 then true else false end from CotacaoEntity c "
            + "where c.id = :idCotacao and c.ativoVariavel.carteira.idUsuario = :idUsuario")
    boolean pertenceAoUsuario(@Param("idCotacao") Long idCotacao,
                              @Param("idUsuario") Long idUsuario);
}
