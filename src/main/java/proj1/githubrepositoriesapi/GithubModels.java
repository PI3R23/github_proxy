package proj1.githubrepositoriesapi;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

record ErrorResponse(int status, String message) {}

record RepositoryResponse(String repositoryName, String ownerLogin, List<BranchInfo> branches) {}

record BranchInfo(String name, String lastCommitSha) {}

record GithubRepoDto(
        String name,
        GithubOwnerDto owner,
        boolean fork,
        @JsonProperty("branches_url") String branchesUrl
) {}

record GithubOwnerDto(String login) {}

record GithubBranchDto(
        String name,
        GithubCommitDto commit
) {}

record GithubCommitDto(String sha) {}