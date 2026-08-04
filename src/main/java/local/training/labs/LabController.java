package local.training.labs;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class LabController {
    private final JwtService jwtService;
    private final Map<String, String> statusByUser = new ConcurrentHashMap<>();

    public LabController(JwtService jwtService) {
        this.jwtService = jwtService;
        statusByUser.put("alice", "No changes yet");
    }

    @PostMapping("/api/csrf/login")
    public Map<String, String> csrfLogin(@RequestBody Login body, HttpServletResponse response) {
        requireDemoCredentials(body);
        String jwt = jwtService.issue(body.username());

        // INTENTIONALLY INSECURE: Cross-site cookie + no CSRF token.
        // HttpOnly only prevents JavaScript from reading it; the browser still sends it.
        response.addHeader(HttpHeaders.SET_COOKIE,
                "csrf_session=" + jwt + "; Path=/; HttpOnly; Secure; SameSite=None; Max-Age=900");
        return Map.of("message", "CSRF lab: Cookie set", "user", body.username());
    }

    @PostMapping("/api/csrf/change-status")
    public Map<String, String> csrfChangeStatus(
            @CookieValue(name = "csrf_session", required = false) String token,
            @RequestParam String status) {
        String user = requireToken(token);
        // INTENTIONALLY INSECURE: No CSRF token or Origin validation.
        statusByUser.put(user, status);
        return Map.of("message", "Status changed", "user", user, "status", status);
    }

    @GetMapping("/api/csrf/status")
    public Map<String, String> csrfStatus(
            @CookieValue(name = "csrf_session", required = false) String token) {
        String user = requireToken(token);
        return Map.of("user", user, "status", statusByUser.getOrDefault(user, ""));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> error(Exception exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", exception.getMessage() == null ? "Unauthorized" : exception.getMessage()));
    }

    private String requireToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token is missing");
        }
        return jwtService.subject(token);
    }

    private void requireDemoCredentials(Login body) {
        if (!"alice".equals(body.username()) || !"learning123".equals(body.password())) {
            throw new IllegalArgumentException("The lab credentials are alice / learning123");
        }
    }

    public record Login(String username, String password) {}
}
