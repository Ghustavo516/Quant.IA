package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CarteiraEntity;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CarteiraRepository extends JpaRepository<CarteiraEntity, Long> {

    Optional<CarteiraEntity> findByIdAndIdUsuario(Long id, Long idUsuario);

    List<CarteiraEntity> findByIdUsuario(Long idUsuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CarteiraEntity c where c.id = :id and c.idUsuario = :usuarioId")
    Optional<CarteiraEntity> buscarParaAlteracao(Long id, Long usuarioId);
}
