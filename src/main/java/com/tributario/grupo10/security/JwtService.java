package com.tributario.grupo10.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    @Value("${app.security.jwt.secret}")
    private String secret;

    @Value("${app.security.jwt.expiration-minutes}")
    private long expirationMinutes;

    @Value("${app.security.jwt.issuer}")
    private String issuer;

    private SecretKey clave;

    @PostConstruct
    void init() {
        this.clave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String emitir(CustomUserDetails principal) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(expirationMinutes, ChronoUnit.MINUTES);

        return Jwts.builder()
            .subject(principal.getUsername())
            .issuer(issuer)
            .issuedAt(Date.from(ahora))
            .expiration(Date.from(expira))
            .claims(Map.of(
                "uid", principal.getUsuarioId(),
                "rol", principal.getRolCodigo(),
                "cid", principal.getContribuyenteId() == null ? -1L : principal.getContribuyenteId()
            ))
            .signWith(clave, Jwts.SIG.HS512)
            .compact();
    }

    public Claims parsear(String token) {
        return Jwts.parser()
            .verifyWith(clave)
            .requireIssuer(issuer)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String extraerUsername(String token) {
        return parsear(token).getSubject();
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }
}
