package com.axity.rentavehiculos.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService =
            new JwtService("ClaveDePruebaParaLosTestsDeJwt123456789", 60000);

    @Test
    void generarYValidarToken() {
        String token = jwtService.generateToken("EMP001", "EMPLOYEE");

        Claims claims = jwtService.validateToken(token);
        assertEquals("EMP001", claims.getSubject());
        assertEquals("EMPLOYEE", claims.get("role", String.class));
    }

    @Test
    void tokenAlterado_noEsValido() {
        String token = jwtService.generateToken("EMP001", "EMPLOYEE");
        assertFalse(jwtService.isValid(token + "abc"));
        assertFalse(jwtService.isValid("token-falso"));
    }
}
