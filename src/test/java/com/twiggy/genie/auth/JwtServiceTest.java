package com.twiggy.genie.auth;

import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    @Test
    void generatedTokenHasValidSignatureSubjectAndExpiration() throws Exception {
        String secret = "test-" + UUID.randomUUID() + "-" + UUID.randomUUID();
        JwtService service = new JwtService(secret);
        String token = service.generateToken("user@example.com");

        SignedJWT jwt = SignedJWT.parse(token);
        assertTrue(jwt.verify(new MACVerifier(secret)));
        assertEquals("user@example.com", jwt.getJWTClaimsSet().getSubject());
        assertTrue(jwt.getJWTClaimsSet().getExpirationTime().toInstant().isAfter(java.time.Instant.now()));
    }
}
