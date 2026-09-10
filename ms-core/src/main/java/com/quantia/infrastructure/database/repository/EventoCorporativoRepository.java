package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.EventoCorporativoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoCorporativoRepository extends JpaRepository<EventoCorporativoEntity, Long> {
}
