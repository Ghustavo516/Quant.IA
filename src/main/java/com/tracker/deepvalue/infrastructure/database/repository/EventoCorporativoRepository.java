package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.infrastructure.database.entities.EventoCorporativoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoCorporativoRepository extends JpaRepository<EventoCorporativoEntity, Long> {
}
