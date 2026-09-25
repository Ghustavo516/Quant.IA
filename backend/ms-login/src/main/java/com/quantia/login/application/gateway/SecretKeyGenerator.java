package com.quantia.login.application.gateway;

public interface SecretKeyGenerator {

    String encode(CharSequence rawPassword);
}
