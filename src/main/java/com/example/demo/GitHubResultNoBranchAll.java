package com.example.demo;

import java.util.List;

public record GitHubResultNoBranchAll(
        List<Repository> repositories) {

    record Repository(
            String repositoryName,
            String ownerLogin,
            List<Branch> branches) {

    }

    record Branch(
            String name,
            String lastCommitSha) {

    }
}
