package com.quantia.ms_usuario.infrastructure.database.repositories;

import com.quantia.ms_usuario.infrastructure.database.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    UserEntity findByUsername(String username);

    UserEntity findByEmail(String email);
}
