package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.EventoCorporativoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventoCorporativoRepository extends JpaRepository<EventoCorporativoEntity, Long> {

    @Query("select e from EventoCorporativoEntity e where e.ativoVariavel.id = :idAtivo")
    List<EventoCorporativoEntity> buscarPorAtivo(@Param("idAtivo") Long idAtivo);

    @Query("select case when count(e) > 0 then true else false end from EventoCorporativoEntity e "
            + "where e.id = :idEvento and e.ativoVariavel.carteira.idUsuario = :idUsuario")
    boolean pertenceAoUsuario(@Param("idEvento") Long idEvento,
                              @Param("idUsuario") Long idUsuario);
}
