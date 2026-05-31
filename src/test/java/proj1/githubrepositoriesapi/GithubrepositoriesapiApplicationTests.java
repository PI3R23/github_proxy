package proj1.githubrepositoriesapi;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WireMockTest(httpPort = 8089)
class GithubrepositoriesapiApplicationTests {

    @LocalServerPort
    private int port;

    private RestClient testClient;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", () -> "http://localhost:8089");
    }

    @BeforeEach
    void setUp() {
        this.testClient = RestClient.create("http://localhost:" + port);
    }

    @Test
    void shouldReturnRepositoriesWithoutForks() {
        String username = "testuser";

        stubFor(get(urlEqualTo("/users/" + username + "/repos"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {
                                    "name": "repo-real",
                                    "owner": { "login": "testuser" },
                                    "fork": false
                                  },
                                  {
                                    "name": "repo-forked",
                                    "owner": { "login": "testuser" },
                                    "fork": true
                                  }
                                ]
                                """)));

        stubFor(get(urlEqualTo("/repos/" + username + "/repo-real/branches"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {
                                    "name": "main",
                                    "commit": { "sha": "shasha123" }
                                  }
                                ]
                                """)));

        var response = testClient.get()
                .uri("/api/github/users/{username}", username)
                .retrieve()
                .toEntity(RepositoryResponse[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(1);

        RepositoryResponse repo = response.getBody()[0];
        assertThat(repo.repositoryName()).isEqualTo("repo-real");
        assertThat(repo.ownerLogin()).isEqualTo("testuser");
        assertThat(repo.branches()).hasSize(1);
        assertThat(repo.branches().getFirst().name()).isEqualTo("main");
        assertThat(repo.branches().getFirst().lastCommitSha()).isEqualTo("shasha123");
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() {
        String nonExistingUser = "xxxxxxx";
        stubFor(get(urlEqualTo("/users/" + nonExistingUser + "/repos")).willReturn(notFound()));

        var response = testClient.get()
                .uri("/api/github/users/{username}", nonExistingUser)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), (request, res) -> {})
                .toEntity(ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().message()).contains("User not found on GitHub");
    }
}