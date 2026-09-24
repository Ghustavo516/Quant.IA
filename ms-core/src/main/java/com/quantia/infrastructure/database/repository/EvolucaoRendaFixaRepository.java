package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.EvolucaoRendaFixaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EvolucaoRendaFixaRepository extends JpaRepository<EvolucaoRendaFixaEntity, Long> {

    @Query("select e from EvolucaoRendaFixaEntity e where e.ativoRendaFixa.id = :idAtivo")
    List<EvolucaoRendaFixaEntity> buscarPorAtivo(@Param("idAtivo") Long idAtivo);

    @Query("select case when count(e) > 0 then true else false end from EvolucaoRendaFixaEntity e "
            + "where e.id = :idEvolucao and e.ativoRendaFixa.carteira.idUsuario = :idUsuario")
    boolean pertenceAoUsuario(@Param("idEvolucao") Long idEvolucao,
                              @Param("idUsuario") Long idUsuario);
}
