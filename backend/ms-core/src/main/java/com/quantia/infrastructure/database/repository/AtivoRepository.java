package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AtivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AtivoRepository extends JpaRepository<AtivoEntity, Long> {

    @Query("select case when count(a) > 0 then true else false end from AtivoEntity a "
            + "where a.id = :idAtivo and a.carteira.idUsuario = :idUsuario")
    boolean pertenceAoUsuario(@Param("idAtivo") Long idAtivo,
                              @Param("idUsuario") Long idUsuario);

    @Query("select a from AtivoEntity a where a.carteira.idUsuario = :idUsuario")
    List<AtivoEntity> buscarPorUsuario(@Param("idUsuario") Long idUsuario);
}
