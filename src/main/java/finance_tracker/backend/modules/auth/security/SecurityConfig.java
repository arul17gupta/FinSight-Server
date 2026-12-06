package finance_tracker.backend.modules.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import finance_tracker.backend.modules.auth.repositories.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.Map;

/**
 * Stateless JWT security. Who can do what:
 *   public  - health check, sign-up, sign-in, recruiter demo sign-in
 *   DEMO    - read its own (sample) transactions and analytics, nothing else
 *   USER    - read and change its own transactions
 *   ADMIN   - USER rights plus /api/admin
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String[] WRITERS = {"USER", "ADMIN"};

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // bearer tokens, no cookies to forge
                .cors(Customizer.withDefaults())       // uses the CORS mapping in WebConfig
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api", "/api/", "/api/health", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login", "/api/auth/demo").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/transactions/**").hasAnyRole(WRITERS)
                        .requestMatchers(HttpMethod.PUT, "/api/transactions/**").hasAnyRole(WRITERS)
                        .requestMatchers(HttpMethod.PATCH, "/api/transactions/**").hasAnyRole(WRITERS)
                        .requestMatchers(HttpMethod.DELETE, "/api/transactions/**").hasAnyRole(WRITERS)
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) ->
                                writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Please sign in to continue."))
                        .accessDeniedHandler((request, response, e) ->
                                writeError(response, HttpServletResponse.SC_FORBIDDEN, deniedMessage())))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, userRepository), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static String deniedMessage() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean demo = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_DEMO".equals(a.getAuthority()));
        return demo
                ? "This is a read-only demo account. Create an account to add your own transactions."
                : "You don't have permission to do that.";
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), Map.of("error", message));
    }
}
