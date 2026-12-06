package finance_tracker.backend.modules.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end checks of sign-up, sign-in and what each role may do, through the real
 * security filter chain against an in-memory database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthAndRolesIntegrationTest {

    private static final String ADMIN_EMAIL = "owner@finsight.test"; // matches test properties

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    // ---- helpers -------------------------------------------------------------------------

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@finsight.test";
    }

    private ResultActions register(String name, String email, String password) throws Exception {
        String body = json.writeValueAsString(new java.util.LinkedHashMap<>(java.util.Map.of(
                "name", name, "email", email, "password", password)));
        return mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String tokenFrom(ResultActions result) throws Exception {
        JsonNode node = json.readTree(result.andReturn().getResponse().getContentAsString());
        return node.get("token").asText();
    }

    private String newUserToken() throws Exception {
        return tokenFrom(register("Test User", uniqueEmail(), "password123").andExpect(status().isCreated()));
    }

    private String demoToken() throws Exception {
        return tokenFrom(mvc.perform(post("/api/auth/demo")).andExpect(status().isOk()));
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static String transactionJson(String description) {
        return """
                {"description":"%s","amount":499.00,"date":"%s","category":"Food",
                 "type":"EXPENSE","paymentMethod":"UPI"}""".formatted(description, LocalDate.now().minusDays(1));
    }

    private String createTransaction(String token, String description) throws Exception {
        String response = mvc.perform(post("/api/transactions")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transactionJson(description)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asText();
    }

    // ---- public and unauthenticated access --------------------------------------------------

    @Test
    void healthIsPublicButDataNeedsSignIn() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(get("/api/transactions"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Please sign in to continue."));
        mvc.perform(get("/api/analytics")).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsForgedOrMalformedTokens() throws Exception {
        mvc.perform(get("/api/transactions").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    // ---- sign-up and sign-in ------------------------------------------------------------------

    @Test
    void signUpThenSignInReturnsUserAndPermissions() throws Exception {
        String email = uniqueEmail();
        register("Asha", email.toUpperCase(), "password123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyString())))
                .andExpect(jsonPath("$.user.email").value(email)) // stored in lower case
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.permissions.canEditTransactions").value(true))
                .andExpect(jsonPath("$.permissions.canManageUsers").value(false));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.name").value("Asha"));
    }

    @Test
    void rejectsWrongPasswordDuplicateEmailAndWeakInput() throws Exception {
        String email = uniqueEmail();
        register("Ravi", email, "password123").andExpect(status().isCreated());

        register("Ravi again", email, "password123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("An account with this email already exists."));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Wrong email or password."));

        register("Short", uniqueEmail(), "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Password must be 8 to 72 characters"));

        register("Bad email", "not-an-email", "password123").andExpect(status().isBadRequest());
    }

    @Test
    void nobodyCanSignInToTheDemoAccountWithAPassword() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"demo@finsight.app\",\"password\":\"anything\"}"))
                .andExpect(status().isUnauthorized());
        register("Copycat", "demo@finsight.app", "password123").andExpect(status().isConflict());
    }

    // ---- USER: own data only ------------------------------------------------------------------

    @Test
    void usersSeeAndChangeOnlyTheirOwnTransactions() throws Exception {
        String alice = newUserToken();
        String bob = newUserToken();
        String aliceTx = createTransaction(alice, "Alice lunch");

        mvc.perform(get("/api/transactions").header("Authorization", bearer(alice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description").value("Alice lunch"));

        mvc.perform(get("/api/transactions").header("Authorization", bearer(bob)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Bob can't read, edit or delete it; it looks like it doesn't exist
        mvc.perform(get("/api/transactions/" + aliceTx).header("Authorization", bearer(bob)))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/transactions/" + aliceTx).header("Authorization", bearer(bob))
                        .contentType(MediaType.APPLICATION_JSON).content(transactionJson("Hacked")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/transactions/" + aliceTx).header("Authorization", bearer(bob)))
                .andExpect(status().isNotFound());

        // Analytics are per user too
        mvc.perform(get("/api/analytics").header("Authorization", bearer(alice)))
                .andExpect(jsonPath("$.totalTransactions").value(1));
        mvc.perform(get("/api/analytics").header("Authorization", bearer(bob)))
                .andExpect(jsonPath("$.totalTransactions").value(0));

        // Alice can delete her own
        mvc.perform(delete("/api/transactions/" + aliceTx).header("Authorization", bearer(alice)))
                .andExpect(status().isNoContent());
    }

    @Test
    void validatesTransactions() throws Exception {
        String token = newUserToken();
        mvc.perform(post("/api/transactions").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"\",\"amount\":-5,\"date\":\"2026-01-01\",\"category\":\"Food\",\"type\":\"EXPENSE\",\"paymentMethod\":\"UPI\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", not(emptyString())));
    }

    // ---- DEMO: read-only sample data ------------------------------------------------------------

    @Test
    void recruiterDemoCanReadSampleDataButNotChangeIt() throws Exception {
        String demo = demoToken();

        mvc.perform(get("/api/auth/me").header("Authorization", bearer(demo)))
                .andExpect(jsonPath("$.user.role").value("DEMO"))
                .andExpect(jsonPath("$.permissions.canEditTransactions").value(false));

        mvc.perform(get("/api/transactions").header("Authorization", bearer(demo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(500))));

        mvc.perform(get("/api/analytics/insights").header("Authorization", bearer(demo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.financialHealthScore", greaterThan(0)));

        mvc.perform(post("/api/transactions").header("Authorization", bearer(demo))
                        .contentType(MediaType.APPLICATION_JSON).content(transactionJson("Nope")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error", containsString("read-only demo account")));
    }

    // ---- ADMIN ----------------------------------------------------------------------------------

    @Test
    void onlyTheAdminCanListUsers() throws Exception {
        mvc.perform(get("/api/admin/users").header("Authorization", bearer(newUserToken())))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/users").header("Authorization", bearer(demoToken())))
                .andExpect(status().isForbidden());

        String admin = tokenFrom(register("Owner", ADMIN_EMAIL, "password123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andExpect(jsonPath("$.permissions.canManageUsers").value(true)));

        mvc.perform(get("/api/admin/users").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email", hasItems(ADMIN_EMAIL, "demo@finsight.app")))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }
}
