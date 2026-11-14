package com.quantia.infrastructure.config.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String SECRET = "a-test-key-with-at-least-32-bytes-long";
    private final JwtUtil jwtUtil = new JwtUtil();

    @BeforeEach
    void configurarChave() throws Exception {
        var field = JwtUtil.class.getDeclaredField("jwtSecret");
        field.setAccessible(true);
        field.set(jwtUtil, SECRET);
    }

    @Test
    void aceitaSomenteAccessTokenComUsuarioIdentificadoEExpiracao() {
        assertTrue(jwtUtil.validateToken(jwtUtil.generateToken("gustavo", "42")));
        assertFalse(jwtUtil.validateToken(token("refresh", "42", true)));
        assertFalse(jwtUtil.validateToken(token("access", "42", false)));
        assertFalse(jwtUtil.validateToken(token("access", "invalido", true)));
        assertFalse(jwtUtil.validateToken(token("access", "0", true)));
    }

    private String token(String tipo, String usuario, boolean expira) {
        var builder = Jwts.builder().setSubject("gustavo")
                .claim("token_type", tipo).claim("userId", usuario);
        if (expira) {
            builder.setExpiration(new Date(System.currentTimeMillis() + 60_000));
        }
        return builder.signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)),
                SignatureAlgorithm.HS256).compact();
    }
}
