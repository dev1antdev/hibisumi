package app.identity;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import app.TestDatabase;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@Import(TestDatabase.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class SignInTest {

    private static final String PASSWORD = "correct horse battery";

    @LocalServerPort
    int port;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void startWithAnEmptyServer() {
        jdbc.sql("truncate identity_account, identity_session cascade").update();
    }

    @Test
    void theFirstAccountIsTheAdministratorAndTheOnlyOneWithoutAnInvitation() throws Exception {
        var anna = new Browser();
        assertThat(anna.get("/api/session").body()).isEqualTo("{\"account\":null,\"firstAccount\":true}");

        assertThat(anna.create("  Anna ", PASSWORD).statusCode()).isEqualTo(201);
        assertThat(anna.signIn("Anna", PASSWORD).statusCode()).isEqualTo(204);
        assertThat(anna.get("/api/session").body()).contains("\"name\":\"Anna\"", "\"administrator\":true", "\"firstAccount\":false");

        var boris = new Browser();
        assertThat(boris.get("/api/session").body()).isEqualTo("{\"account\":null,\"firstAccount\":false}");
        assertThat(boris.create("Boris", PASSWORD).statusCode()).isEqualTo(403);
    }

    @Test
    void onlyOneOfManySimultaneousRequestsCreatesTheFirstAccount() throws Exception {
        try (var threads = Executors.newFixedThreadPool(6)) {
            var requests = Stream.of("a", "b", "c", "d", "e", "f")
                    .map(name -> (Callable<Integer>) () -> new Browser().create(name, PASSWORD).statusCode()).toList();
            var results = new ArrayList<Integer>();
            for (var result : threads.invokeAll(requests)) results.add(result.get());
            assertThat(results).containsOnlyOnce(201).containsOnly(201, 403);
        }
        assertThat(jdbc.sql("select count(*) from identity_account").query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void wrongFieldsAreNamed() throws Exception {
        var response = new Browser().create("  ", "short");
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body())
                .contains("\"fields\":{", "\"name\":\"Enter a name.\"", "\"password\":\"Use at least 12 characters.\"")
                .doesNotContain("short");
    }

    @Test
    void signsInWithAnyLetterCaseAndOnlyWithTheRightPassword() throws Exception {
        new Browser().create("Żaneta", PASSWORD);

        assertThat(new Browser().signIn("Żaneta", "wrong password").statusCode()).isEqualTo(401);
        assertThat(new Browser().signIn("nobody", PASSWORD).statusCode()).isEqualTo(401);
        assertThat(new Browser().signIn(" żANETA", PASSWORD).statusCode()).isEqualTo(204);
    }

    @Test
    void theOldSessionStopsWorkingAfterSigningOut() throws Exception {
        var anna = new Browser();
        anna.create("Anna", PASSWORD);
        anna.signIn("Anna", PASSWORD);
        var copy = anna.copy();
        assertThat(copy.get("/api/session").body()).contains("Anna");

        assertThat(anna.send("DELETE", "/api/session", "application/json", "").statusCode()).isEqualTo(204);

        assertThat(anna.get("/api/session").body()).contains("\"account\":null");
        assertThat(copy.get("/api/session").body()).contains("\"account\":null");
    }

    @Test
    void aForgedRequestIsRefused() throws Exception {
        var anna = new Browser();
        anna.create("Anna", PASSWORD);
        anna.signIn("Anna", PASSWORD);
        anna.sendsToken = false;

        assertThat(anna.send("DELETE", "/api/session", "application/json", "").statusCode()).isEqualTo(403);
        assertThat(anna.signIn("Anna", PASSWORD).statusCode()).isEqualTo(403);
        assertThat(anna.get("/api/session").body()).contains("Anna");
    }

    @Test
    void guessingIsSlowedDown() throws Exception {
        var guesser = new Browser();
        for (var i = 0; i < 5; i++) assertThat(guesser.signIn("Anna", "guess number " + i).statusCode()).isEqualTo(401);

        var response = guesser.signIn("Anna", "guess number 6");
        assertThat(response.statusCode()).isEqualTo(429);
        assertThat(response.headers().firstValueAsLong("Retry-After").orElseThrow()).isBetween(1L, 5L);
    }

    @Test
    void theCookieAndTheStoredPasswordAreProtected() throws Exception {
        var anna = new Browser();
        anna.create("Anna", PASSWORD);

        assertThat(cookie(anna.signIn("Anna", PASSWORD))).contains("HttpOnly", "SameSite=Lax", "Max-Age=34560000").doesNotContain("Secure");
        anna.throughHttpsProxy = true;
        assertThat(cookie(anna.signIn("Anna", PASSWORD))).contains("Secure");

        assertThat(jdbc.sql("select password_hash from identity_account").query(String.class).single())
                .startsWith("{pbkdf2-sha256-600k}").doesNotContain(PASSWORD);
        assertThat(jdbc.sql("select string_agg(encode(attribute_bytes, 'escape'), '') from identity_session_attributes").query(String.class).single())
                .contains("SecurityContext").doesNotContain("pbkdf2").doesNotContain(PASSWORD);
    }

    private static String cookie(HttpResponse<String> response) {
        return response.headers().allValues("Set-Cookie").stream().filter(value -> value.startsWith("SESSION=")).findFirst().orElseThrow();
    }

    /** Keeps cookies and sends the protection token back, as the frontend does. */
    private class Browser {

        private final CookieManager cookies = new CookieManager();
        private final HttpClient http = HttpClient.newBuilder().cookieHandler(cookies).build();
        boolean sendsToken = true;
        boolean throughHttpsProxy;

        HttpResponse<String> create(String name, String password) throws Exception {
            return send("POST", "/api/accounts", "application/json", "{\"name\":\"%s\",\"password\":\"%s\"}".formatted(name, password));
        }

        HttpResponse<String> signIn(String name, String password) throws Exception {
            var form = "name=" + URLEncoder.encode(name, UTF_8)
                    + "&password=" + URLEncoder.encode(password, UTF_8);
            return send("POST", "/api/session", "application/x-www-form-urlencoded", form);
        }

        HttpResponse<String> get(String path) throws Exception {
            return http.send(HttpRequest.newBuilder(uri(path)).build(), BodyHandlers.ofString());
        }

        HttpResponse<String> send(String method, String path, String type, String body) throws Exception {
            if (token().isEmpty()) get("/api/session");
            var request = HttpRequest.newBuilder(uri(path)).method(method, BodyPublishers.ofString(body)).header("Content-Type", type);
            if (sendsToken) request.header("X-XSRF-TOKEN", token().getFirst());
            if (throughHttpsProxy) request.header("X-Forwarded-Proto", "https");
            return http.send(request.build(), BodyHandlers.ofString());
        }

        Browser copy() {
            var copy = new Browser();
            for (var cookie : cookies.getCookieStore().getCookies()) copy.cookies.getCookieStore().add(uri("/"), (HttpCookie) cookie.clone());
            return copy;
        }

        private List<String> token() {
            return cookies.getCookieStore().getCookies().stream().filter(cookie -> cookie.getName().equals("XSRF-TOKEN")).map(HttpCookie::getValue).toList();
        }

        private URI uri(String path) {
            return URI.create("http://localhost:" + port + path);
        }
    }
}
