package com.quantia.ms_usuario.infrastructure.config.usecase;

import com.quantia.ms_usuario.application.gateway.SecretKeyGenerator;
import com.quantia.ms_usuario.infrastructure.security.SecretKeyGeneratorImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityBeansConfig {

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKeyGenerator secretKeyGenerator(PasswordEncoder passwordEncoder){
        return new SecretKeyGeneratorImpl(passwordEncoder);
    }


}
