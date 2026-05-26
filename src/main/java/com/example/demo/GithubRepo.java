package com.example.demo;

record GithubRepo(
        String name,
        boolean fork,
        Owner owner) {
    record Owner(String login) {

    }
}
