package com.quantia.ms_usuario.application.gateway;

public interface SecretKeyGenerator {

    String encode(CharSequence rawPassword);
}
