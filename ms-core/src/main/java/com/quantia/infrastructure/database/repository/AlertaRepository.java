package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AlertaEntity;
import com.quantia.domain.enums.StatusAlertaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlertaRepository extends JpaRepository<AlertaEntity, Long> {

    @Query("select a from AlertaEntity a where a.ativo.carteira.id = :idCarteira")
    List<AlertaEntity> buscarPorCarteira(@Param("idCarteira") Long idCarteira);

    @Query("select a from AlertaEntity a "
            + "where a.ativo.carteira.id = :idCarteira and a.statusAlertaEnum = :status")
    List<AlertaEntity> buscarPorCarteiraEStatus(@Param("idCarteira") Long idCarteira,
                                                @Param("status") StatusAlertaEnum status);

    @Query("select case when count(a) > 0 then true else false end from AlertaEntity a "
            + "where a.id = :idAlerta and a.ativo.carteira.idUsuario = :idUsuario")
    boolean pertenceAoUsuario(@Param("idAlerta") Long idAlerta,
                              @Param("idUsuario") Long idUsuario);
}
