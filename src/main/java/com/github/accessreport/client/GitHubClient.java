package com.github.accessreport.client;

import com.github.accessreport.dto.RepoDTO;
import com.github.accessreport.dto.UserDTO;
import com.github.accessreport.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class GitHubClient {

    @Autowired
    private WebClient webClient;

    public Mono<List<RepoDTO>> getRepositories(String org,int page) {
        return webClient.get()
                .uri("/orgs/{org}/repos?per_page=100&page={page}", org, page)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .map(body -> new CustomException("GitHub API Error (Repos): " + body)))
                .bodyToFlux(RepoDTO.class)
                .collectList();
    }
    // Using contributors as approximation since collaborators API requires admin access
    public Mono<List<UserDTO>> getCollaborators(String org, String repo) {
        return webClient.get()
                .uri("/repos/{org}/{repo}/contributors", org, repo)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .map(body -> new CustomException(
                                        "GitHub API Error (Contributors) for repo " + repo + ": " + body)))
                .bodyToFlux(UserDTO.class)
                .collectList();
    }
}