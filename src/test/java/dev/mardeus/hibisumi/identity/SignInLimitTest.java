package dev.mardeus.hibisumi.identity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class SignInLimitTest {

    private Instant now = Instant.parse("2027-01-01T12:00:00Z");
    private final SignInLimit limit = new SignInLimit(new Clock() {
        @Override public Instant instant() { return now; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
    });

    @Test
    void eachFurtherAttemptWaitsLongerUpToAMinute() throws Exception {
        for (var i = 0; i < 5; i++) assertThat(waitFor("Anna")).isNull();
        for (var seconds : new int[] {5, 10, 20, 40, 60, 60}) {
            assertThat(waitFor("Anna")).isEqualTo(String.valueOf(seconds));
            now = now.plusSeconds(seconds);
            assertThat(waitFor("Anna")).isNull();
        }
    }

    @Test
    void otherNamesAndAddressesAreNotHeldUp() throws Exception {
        for (var i = 0; i < 5; i++) waitFor("Anna");
        assertThat(waitFor(" aNNA ")).isEqualTo("5");
        assertThat(waitFor("Boris")).isNull();
        assertThat(waitFor(request("Anna", "10.0.0.2"))).isNull();
    }

    @Test
    void signingInClearsTheCount() throws Exception {
        for (var i = 0; i < 4; i++) waitFor("Anna");
        limit.reset(request("Anna", "10.0.0.1"));
        for (var i = 0; i < 5; i++) assertThat(waitFor("Anna")).isNull();
    }

    private String waitFor(String name) throws Exception {
        return waitFor(request(name, "10.0.0.1"));
    }

    private String waitFor(MockHttpServletRequest request) throws Exception {
        var response = new MockHttpServletResponse();
        limit.doFilter(request, response, new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(response.getHeader("Retry-After") == null ? 200 : 429);
        return response.getHeader("Retry-After");
    }

    private static MockHttpServletRequest request(String name, String address) {
        var request = new MockHttpServletRequest("POST", "/api/session");
        request.setParameter("name", name);
        request.setRemoteAddr(address);
        return request;
    }
}
