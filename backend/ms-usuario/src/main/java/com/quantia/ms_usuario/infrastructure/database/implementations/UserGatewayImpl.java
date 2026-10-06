package com.quantia.ms_usuario.infrastructure.database.implementations;

import com.quantia.ms_usuario.application.gateway.UserGateway;
import com.quantia.ms_usuario.domain.UserDomain;
import com.quantia.ms_usuario.infrastructure.database.entities.UserEntity;
import com.quantia.ms_usuario.infrastructure.database.mappers.UserEntityMapper;
import com.quantia.ms_usuario.infrastructure.database.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserGatewayImpl implements UserGateway {

    private final UserRepository userRepository;

    @Override
    public UserDomain save(UserDomain userDomain) {
        UserEntity userEntity = UserEntityMapper.INSTANCE.toEntity(userDomain);
        return UserEntityMapper.INSTANCE.toDomain(userRepository.save(userEntity));
    }

    @Override
    public Optional<UserDomain> findById(Long userId) {
        return userRepository.findById(userId)
                .map(UserEntityMapper.INSTANCE::toDomain);
    }

    @Override
    public Optional<UserDomain> findByEmail(String email) {
        return Optional.ofNullable(userRepository.findByEmail(email))
                .map(UserEntityMapper.INSTANCE::toDomain);
    }

    @Override
    public Optional<UserDomain> findByUsername(String username) {
        return Optional.ofNullable(userRepository.findByUsername(username))
                .map(UserEntityMapper.INSTANCE::toDomain);
    }

    @Override
    public List<UserDomain> findAll() {
        return userRepository.findAll()
                .stream()
                .map(UserEntityMapper.INSTANCE::toDomain)
                .toList();
    }

    @Override
    public void delete(Long userId) {
        userRepository.deleteById(userId);
    }
}
