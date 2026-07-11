package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.infrastructure.database.entities.CarteiraEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarteiraRepository extends JpaRepository<CarteiraEntity, Long> {
}
