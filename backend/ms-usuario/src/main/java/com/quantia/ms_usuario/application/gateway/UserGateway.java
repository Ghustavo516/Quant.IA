package com.quantia.ms_usuario.application.gateway;

import com.quantia.ms_usuario.domain.UserDomain;

import java.util.List;
import java.util.Optional;

public interface UserGateway {

    UserDomain save(UserDomain userDomain);

    Optional<UserDomain> findById(Long userId);

    Optional<UserDomain> findByEmail(String email);

    Optional<UserDomain> findByUsername(String username);

    List<UserDomain> findAll();

    void delete(Long userId);
}
