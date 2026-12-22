package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.NotificacaoAlertaEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoAlertaRepository
        extends JpaRepository<NotificacaoAlertaEntity, Long>, NotificacaoAlertaRepositoryCustom {}
