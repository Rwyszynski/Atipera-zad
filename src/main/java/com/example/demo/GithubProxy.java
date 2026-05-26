package com.example.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class GithubProxy {
    private final RestClient restClient;

    GithubProxy(@Value("${github.api.url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Accept", "application/vnd.github+json")
                .build();
    }

    GithubRepo[] getAllRepos(String username) {
        return restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .body(GithubRepo[].class);
    }

    GithubBranch[] getAllBranches(String username, String repo) {
        return restClient.get()
                .uri("/repos/{username}/{repo}/branches", username, repo)
                .retrieve()
                .body(GithubBranch[].class);
    }
}
