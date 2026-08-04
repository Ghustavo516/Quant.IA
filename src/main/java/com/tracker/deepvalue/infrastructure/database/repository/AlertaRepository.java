package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.infrastructure.database.entities.AlertaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<AlertaEntity, Long> {

    List<AlertaEntity> findByCarteiraId(Long carteiraId);

    List<AlertaEntity> findByCarteiraIdAndStatusAlertaEnum(Long carteiraId, StatusAlertaEnum statusAlertaEnum);
}
