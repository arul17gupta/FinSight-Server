package finance_tracker.backend.modules.auth.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Sign-up and sign-in failures, mapped to a status and a message the user can read. */
@Getter
public class AuthException extends RuntimeException {

    private final HttpStatus status;

    private AuthException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static AuthException emailTaken() {
        return new AuthException(HttpStatus.CONFLICT, "An account with this email already exists.");
    }

    public static AuthException wrongCredentials() {
        return new AuthException(HttpStatus.UNAUTHORIZED, "Wrong email or password.");
    }

    public static AuthException disabled() {
        return new AuthException(HttpStatus.FORBIDDEN, "This account has been disabled.");
    }

    public static AuthException demoUnavailable() {
        return new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "The demo account isn't ready yet. Try again in a moment.");
    }
}
