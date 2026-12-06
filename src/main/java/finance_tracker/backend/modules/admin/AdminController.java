package finance_tracker.backend.modules.admin;

import finance_tracker.backend.modules.auth.entities.Role;
import finance_tracker.backend.modules.auth.repositories.UserRepository;
import finance_tracker.backend.modules.transaction.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

/** Admin-only views. SecurityConfig also restricts /api/admin/** to ADMIN. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository users;
    private final TransactionRepository transactions;

    public record UserSummary(String id, String name, String email, Role role, boolean enabled,
                              Instant createdAt, long transactionCount) {
    }

    @GetMapping("/users")
    public List<UserSummary> listUsers() {
        return users.findAllByOrderByCreatedAtDesc().stream()
                .map(u -> new UserSummary(u.getId().toString(), u.getName(), u.getEmail(), u.getRole(),
                        u.isEnabled(), u.getCreatedAt(), transactions.countByUserId(u.getId())))
                .toList();
    }
}
