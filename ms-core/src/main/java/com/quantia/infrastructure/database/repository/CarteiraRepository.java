package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CarteiraEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarteiraRepository extends JpaRepository<CarteiraEntity, Long> {
}
