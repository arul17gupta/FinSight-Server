package finance_tracker.backend.modules.auth.dto;

import finance_tracker.backend.modules.auth.entities.Role;
import finance_tracker.backend.modules.auth.entities.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/** Request and response bodies for /api/auth. */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Name is required")
            @Size(max = 60, message = "Name must be 60 characters or fewer")
            String name,

            @NotBlank(message = "Email is required")
            @Email(message = "Enter a valid email")
            @Size(max = 254, message = "Email is too long")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
            String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password) {
    }

    public record UserDto(String id, String name, String email, Role role) {
        public static UserDto from(User user) {
            return new UserDto(user.getId().toString(), user.getName(), user.getEmail(), user.getRole());
        }
    }

    /** What the signed-in user may do. The web app reads these flags, never role names. */
    public record Permissions(boolean canEditTransactions, boolean canManageUsers) {
        public static Permissions of(Role role) {
            return new Permissions(role.canEditTransactions(), role.canManageUsers());
        }
    }

    public record Session(String token, Instant expiresAt, UserDto user, Permissions permissions) {
    }
}
