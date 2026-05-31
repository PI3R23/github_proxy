package proj1.githubrepositoriesapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class GithubClient {

    private final RestClient restClient;

    public GithubClient(@Value("${github.api.url}") String githubApiUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(githubApiUrl)
                .build();
    }

    List<GithubRepoDto> getUserRepositories(String username) {
        GithubRepoDto[] response = restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, res) -> {
                    throw new UserNotFoundException("User not found on GitHub: " + username);
                })
                .body(GithubRepoDto[].class);

        return response != null ? Arrays.asList(response) : Collections.emptyList();
    }

    List<GithubBranchDto> getRepositoryBranches(String username, String repoName) {
        GithubBranchDto[] response = restClient.get()
                .uri("/repos/{username}/{repoName}/branches", username, repoName)
                .retrieve()
                .body(GithubBranchDto[].class);

        return response != null ? Arrays.asList(response) : Collections.emptyList();
    }
}

class UserNotFoundException extends RuntimeException {
    UserNotFoundException(String message) {
        super(message);
    }
}