package finance_tracker.backend.modules.auth.controller;

import finance_tracker.backend.modules.auth.dto.AuthDtos.LoginRequest;
import finance_tracker.backend.modules.auth.dto.AuthDtos.RegisterRequest;
import finance_tracker.backend.modules.auth.dto.AuthDtos.Session;
import finance_tracker.backend.modules.auth.security.AuthUser;
import finance_tracker.backend.modules.auth.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Session> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public Session login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** One click, no password: signs in to the shared read-only demo account. */
    @PostMapping("/demo")
    public Session demo() {
        return authService.demo();
    }

    /** The current user and permissions, with a fresh token. */
    @GetMapping("/me")
    public Session me(@AuthenticationPrincipal AuthUser user) {
        return authService.refresh(user);
    }
}
