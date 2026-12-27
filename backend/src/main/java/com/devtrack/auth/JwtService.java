package com.devtrack.auth;

import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
class JwtService {

    private final JwtEncoder encoder;
    private final Duration timeToLive;

    JwtService(JwtEncoder encoder, @Value("${app.security.jwt-ttl-minutes:15}") long ttlMinutes) {
        this.encoder = encoder;
        this.timeToLive = Duration.ofMinutes(ttlMinutes);
    }

    AuthResponse issue(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(timeToLive);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("devtrack")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(String.valueOf(user.getId()))
                .claim("email", user.getEmail())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthResponse(token, expiresAt, user.getEmail());
    }
}