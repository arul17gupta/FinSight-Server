package finance_tracker.backend.modules.auth.security;

import finance_tracker.backend.modules.auth.entities.Role;

import java.util.UUID;

/** The signed-in user, as controllers receive it through @AuthenticationPrincipal. */
public record AuthUser(UUID id, String email, Role role) {
}
