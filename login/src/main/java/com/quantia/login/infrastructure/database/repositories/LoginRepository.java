package com.quantia.login.infrastructure.database.repositories;

import com.quantia.login.infrastructure.database.entities.LoginEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginRepository extends JpaRepository<LoginEntity, Long> {

    LoginEntity findByUsername(String username);
}
