package dev.mardeus.hibisumi;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    RestTestClient client;

    @Test
    void startsOnAnEmptyDatabase() {
        client.get().uri("/actuator/health").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.status").isEqualTo("UP");
    }

    @Test
    void reloadingAPageOpensTheFrontend() {
        for (var page : new String[] {"/", "/some/nested/page"}) {
            client.get().uri(page).exchange()
                    .expectStatus().isOk()
                    .expectBody(String.class).value(html -> assertThat(html).contains("test page"));
        }
    }

    @Test
    void unknownApiAndAssetAddressesAreNotPages() {
        for (var address : new String[] {"/api/unknown", "/actuator/unknown", "/assets/unknown.js"}) {
            client.get().uri(address).exchange().expectStatus().isNotFound();
        }
    }
}
