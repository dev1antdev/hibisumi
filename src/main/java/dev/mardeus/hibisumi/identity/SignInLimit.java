package dev.mardeus.hibisumi.identity;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

class SignInLimit extends OncePerRequestFilter {

    private static final int FREE_ATTEMPTS = 5;
    private static final int REMEMBERED = 10_000;

    private record Attempts(int count, Instant nextAt) {}

    private final Clock clock;
    private final Map<String, Attempts> attempts = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Attempts> eldest) {
            return size() > REMEMBERED;
        }
    };

    SignInLimit(Clock clock) {
        this.clock = clock;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !(request.getMethod().equals("POST") && request.getRequestURI().equals("/api/session"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var wait = register(key(request));
        if (wait.isPositive()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(wait.plusMillis(999).toSeconds()));
            return;
        }
        chain.doFilter(request, response);
    }

    void reset(HttpServletRequest request) {
        synchronized (attempts) {
            attempts.remove(key(request));
        }
    }

    private Duration register(String key) {
        // Counted before the password is checked. Otherwise many requests at once would slip past the limit.
        var now = clock.instant();
        synchronized (attempts) {
            var last = attempts.getOrDefault(key, new Attempts(0, now));
            if (last.nextAt.isAfter(now)) return Duration.between(now, last.nextAt);
            var count = last.count + 1;
            var wait = count < FREE_ATTEMPTS ? 0 : Math.min(60, 5L << Math.min(count - FREE_ATTEMPTS, 4));
            attempts.put(key, new Attempts(count, now.plusSeconds(wait)));
            return Duration.ZERO;
        }
    }

    private static String key(HttpServletRequest request) {
        var name = request.getParameter("name");
        name = name == null ? "" : name.strip().toLowerCase(Locale.ROOT);
        return request.getRemoteAddr() + " " + name.substring(0, Math.min(name.length(), 50));
    }
}
