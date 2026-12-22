package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CarteiraEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarteiraRepository
        extends JpaRepository<CarteiraEntity, Long>, CarteiraRepositoryCustom {

    Optional<CarteiraEntity> findByIdAndIdUsuario(Long id, Long idUsuario);
}
