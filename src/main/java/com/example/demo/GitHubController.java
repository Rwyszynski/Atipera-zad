package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/repo")
class GitHubController {
    private final GithubService githubService;

    GitHubController(GithubService githubService) {
        this.githubService = githubService;
    }

    @GetMapping("/{username}")
    ResponseEntity<GitHubResultNoBranchAll> retrieveAllRepos(@PathVariable String username){
    return ResponseEntity.ok(githubService.fetchAllRepos(username));
    }
}
