package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AtivoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtivoRepository extends JpaRepository<AtivoEntity, Long> { }
