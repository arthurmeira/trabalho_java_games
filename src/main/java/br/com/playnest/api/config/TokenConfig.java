package br.com.playnest.api.config;

import br.com.playnest.api.entity.Role;
import br.com.playnest.api.entity.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Component
public class TokenConfig {
    private final Algorithm algorithm;
    private final long expirationHours;

    public TokenConfig(@Value("${security.jwt.secret}") String secret,
                       @Value("${security.jwt.expiration-hours}") long expirationHours) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expirationHours = expirationHours;
    }

    public String generateToken(Usuario usuario) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(usuario.getEmail())
                .withClaim("usuarioId", usuario.getId())
                .withClaim("role", usuario.getRole().name())
                .withIssuedAt(now)
                .withExpiresAt(now.plus(expirationHours, ChronoUnit.HOURS))
                .sign(algorithm);
    }

    public Optional<JWTUsuarioData> validateToken(String token) {
        try {
            DecodedJWT jwt = JWT.require(algorithm).build().verify(token);
            String role = jwt.getClaim("role").asString();
            Long usuarioId = jwt.getClaim("usuarioId").asLong();
            if (role == null || usuarioId == null || jwt.getSubject() == null) {
                return Optional.empty();
            }
            return Optional.of(new JWTUsuarioData(
                    usuarioId,
                    jwt.getSubject(),
                    Role.valueOf(role)
            ));
        } catch (JWTVerificationException | IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}
