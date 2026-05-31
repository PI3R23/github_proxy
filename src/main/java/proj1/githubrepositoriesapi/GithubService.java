package proj1.githubrepositoriesapi;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GithubService {

    private final GithubClient githubClient;

    GithubService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<RepositoryResponse> getUserRepositoriesWithBranches(String username) {
        List<GithubRepoDto> repos = githubClient.getUserRepositories(username);

        return repos.stream()
                .filter(repo -> !repo.fork())
                .map(repo -> {
                    List<GithubBranchDto> branches = githubClient.getRepositoryBranches(repo.owner().login(), repo.name());

                    List<BranchInfo> branchInfos = branches.stream()
                            .map(b -> new BranchInfo(b.name(), b.commit().sha()))
                            .toList();

                    return new RepositoryResponse(repo.name(), repo.owner().login(), branchInfos);
                })
                .toList();
    }
}