package local.training.labs;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {
    // LAB ONLY: A real secret belongs in a secret manager or environment variable.
    private final Algorithm algorithm = Algorithm.HMAC256("local-lab-secret-change-in-production");
    private final JWTVerifier verifier = JWT.require(algorithm)
            .withIssuer("local-security-lab")
            .build();

    public String issue(String username) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer("local-security-lab")
                .withSubject(username)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plus(15, ChronoUnit.MINUTES)))
                .sign(algorithm);
    }

    public String subject(String token) {
        return verifier.verify(token).getSubject();
    }
}
