package finance_tracker.backend.modules.auth.services;

import finance_tracker.backend.modules.auth.dto.AuthDtos.*;
import finance_tracker.backend.modules.auth.entities.Role;
import finance_tracker.backend.modules.auth.entities.User;
import finance_tracker.backend.modules.auth.exception.AuthException;
import finance_tracker.backend.modules.auth.repositories.UserRepository;
import finance_tracker.backend.modules.auth.security.AuthUser;
import finance_tracker.backend.modules.auth.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    /** The shared read-only account behind the "Explore as a recruiter" button. */
    public static final String DEMO_EMAIL = "demo@finsight.app";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String adminEmail;

    public AuthService(UserRepository users,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       @Value("${finsight.admin-email:}") String adminEmail) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.adminEmail = normalize(adminEmail);
    }

    @Transactional
    public Session register(RegisterRequest request) {
        String email = normalize(request.email());
        if (email.equals(DEMO_EMAIL) || users.existsByEmail(email)) {
            throw AuthException.emailTaken();
        }
        // The owner's email (FINSIGHT_ADMIN_EMAIL) becomes the admin; everyone else is a USER
        Role role = !adminEmail.isEmpty() && email.equals(adminEmail) ? Role.ADMIN : Role.USER;
        User user = users.save(User.builder()
                .name(request.name().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(role)
                .build());
        return sessionFor(user);
    }

    @Transactional(readOnly = true)
    public Session login(LoginRequest request) {
        User user = users.findByEmail(normalize(request.email()))
                .filter(u -> u.getRole() != Role.DEMO) // the demo account has no usable password
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(AuthException::wrongCredentials);
        if (!user.isEnabled()) {
            throw AuthException.disabled();
        }
        return sessionFor(user);
    }

    @Transactional(readOnly = true)
    public Session demo() {
        return users.findByEmail(DEMO_EMAIL)
                .map(this::sessionFor)
                .orElseThrow(AuthException::demoUnavailable);
    }

    @Transactional(readOnly = true)
    public Session refresh(AuthUser current) {
        return users.findById(current.id())
                .map(this::sessionFor)
                .orElseThrow(AuthException::wrongCredentials);
    }

    private Session sessionFor(User user) {
        JwtService.IssuedToken token = jwtService.issue(user);
        return new Session(token.token(), token.expiresAt(), UserDto.from(user), Permissions.of(user.getRole()));
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
