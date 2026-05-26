package com.example.demo;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "github.api.url=http://localhost:8089"
        }
)
class GithubControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private static WireMockServer wireMockServer;

    private RestClient restClient;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(8089);
        wireMockServer.start();
        configureFor("localhost", 8089);
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @BeforeEach
    void setup() {
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        stubFor(get(urlEqualTo("/users/testuser/repos"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name": "repo1","fork": false,"owner":{"login":"testuser"}},
                                  {"name": "repo2","fork": true,"owner":{"login":"testuser"}}
                                ]
                                """)));

        stubFor(get(urlEqualTo("/repos/testuser/repo1/branches"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name":"main","commit":{"sha":"abc123"}},
                                  {"name":"dev","commit":{"sha":"def456"}}
                                ]
                                """)));


        stubFor(get(urlEqualTo("/users/nobranchuser/repos"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {"name": "emptyRepo","fork": false,"owner":{"login":"nobranchuser"}}
                                ]
                                """)));

        stubFor(get(urlEqualTo("/repos/nobranchuser/emptyRepo/branches"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]")));

        // Scenariusz 3: użytkownik nie istnieje
        stubFor(get(urlEqualTo("/users/unknownuser/repos"))
                .willReturn(aResponse()
                        .withStatus(404)));
    }

    @Test
    void testFetchRepos_FilterForks() {
        var response = restClient.get()
                .uri("/repo/testuser")
                .retrieve()
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("repo1", "testuser", "main", "abc123");
        assertThat(response.getBody()).doesNotContain("repo2");
    }

    @Test
    void testUserNotFound_ShouldReturnCustom404() {

        assertThatThrownBy(() -> restClient.get()
                .uri("/repo/unknownuser")
                .retrieve()
                .toEntity(String.class))
                .isInstanceOf(RestClientResponseException.class)
                .satisfies(ex -> {
                    RestClientResponseException rce = (RestClientResponseException) ex;

                    assertThat(rce.getStatusCode().value()).isEqualTo(404);

                    String body = rce.getResponseBodyAsString();
                    assertThat(body).contains("\"status\":404");
                    assertThat(body).contains("\"message\"");
                });
    }

    @Test
    void testRepoWithoutBranches_ShouldReturnEmpty() {
        var response = restClient.get()
                .uri("/repo/nobranchuser")
                .retrieve()
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("emptyRepo", "nobranchuser");
        assertThat(response.getBody()).doesNotContain("sha");
    }
}
