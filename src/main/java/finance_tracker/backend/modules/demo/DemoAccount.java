package finance_tracker.backend.modules.demo;

import finance_tracker.backend.modules.auth.entities.Role;
import finance_tracker.backend.modules.auth.entities.User;
import finance_tracker.backend.modules.auth.repositories.UserRepository;
import finance_tracker.backend.modules.auth.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * The shared read-only account that the "Explore as a recruiter" button signs in to.
 * Its password is random and never stored anywhere, so nobody can sign in to it with a
 * password; the only way in is POST /api/auth/demo.
 */
@Component
@RequiredArgsConstructor
class DemoAccount {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    UUID ensureExists() {
        return users.findByEmail(AuthService.DEMO_EMAIL)
                .map(User::getId)
                .orElseGet(() -> users.save(User.builder()
                        .name("Demo Recruiter")
                        .email(AuthService.DEMO_EMAIL)
                        .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                        .role(Role.DEMO)
                        .build()).getId());
    }
}
