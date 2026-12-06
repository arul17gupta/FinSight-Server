package finance_tracker.backend.modules.demo;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * When the public demo runs in read-only mode, reject every write request so
 * visitors can't change or wipe the demo data.
 */
@Component
public class DemoReadOnlyFilter extends OncePerRequestFilter {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final boolean readOnly;

    public DemoReadOnlyFilter(@Value("${finsight.demo.read-only:false}") boolean readOnly) {
        this.readOnly = readOnly;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !readOnly
                || !request.getRequestURI().startsWith("/api/")
                || !WRITE_METHODS.contains(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.getWriter().write("{\"error\":\"This demo is read-only. Run FinSight locally to add or edit transactions.\"}");
    }
}
