package com.example.demo;

record GithubBranch(
        String name,
        Commit commit) {
    public record Commit(String sha) {

    }
}
