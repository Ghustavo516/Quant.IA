package com.quantia.ms_usuario.infrastructure.security;

import com.quantia.ms_usuario.application.gateway.SecretKeyGenerator;
import org.springframework.security.crypto.password.PasswordEncoder;

public class SecretKeyGeneratorImpl implements SecretKeyGenerator {

    private final PasswordEncoder passwordEncoder;

    public SecretKeyGeneratorImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public String encode(CharSequence rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}
