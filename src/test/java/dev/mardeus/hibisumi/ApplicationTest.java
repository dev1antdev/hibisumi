package dev.mardeus.hibisumi;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

@Import(TestDatabase.class)
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTest {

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
        client.get().uri("/assets/unknown.js").exchange().expectStatus().isNotFound();
        for (var address : new String[] {"/api/unknown", "/actuator/unknown"}) {
            client.get().uri(address).exchange().expectStatus().isUnauthorized();
        }
    }
}
