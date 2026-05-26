package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import java.util.Arrays;
import java.util.List;

@Service
public class GithubService {

    private final GithubProxy githubProxy;

    public GithubService(GithubProxy githubProxy) {
        this.githubProxy = githubProxy;
    }

    public GitHubResultNoBranchAll fetchAllRepos(String username) {
        try {
            GithubRepo[] repos = githubProxy.getAllRepos(username);

            List<GitHubResultNoBranchAll.Repository> result = Arrays.stream(repos)
                    .filter(repo -> !repo.fork())
                    .map(repo -> addBranches(repo, username))
                    .toList();

            return new GitHubResultNoBranchAll(result);

        } catch (HttpClientErrorException.NotFound ex) {
            throw new UserNotFoundException("User '" + username + "' not found");
        }
    }

    private GitHubResultNoBranchAll.Repository addBranches(GithubRepo repo, String username) {
        GithubBranch[] branches;

        try {
            branches = githubProxy.getAllBranches(username, repo.name());
        } catch (HttpClientErrorException.NotFound ex) {
            branches = new GithubBranch[0];
        }

        List<GitHubResultNoBranchAll.Branch> branchList = Arrays.stream(branches)
                .map(b -> new GitHubResultNoBranchAll.Branch(
                        b.name(),
                        b.commit() != null ? b.commit().sha() : null
                ))
                .toList();

        return new GitHubResultNoBranchAll.Repository(
                repo.name(),
                repo.owner().login(),
                branchList);
    }
}
