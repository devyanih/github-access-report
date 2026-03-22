package com.github.accessreport.service.impl;

import com.github.accessreport.client.GitHubClient;
import com.github.accessreport.dto.AccessReportDTO;
import com.github.accessreport.dto.RepoDTO;
import com.github.accessreport.dto.UserDTO;
import com.github.accessreport.exception.CustomException;
import com.github.accessreport.service.AccessReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class AccessReportServiceImpl implements AccessReportService {

    private final GitHubClient gitHubClient;

    public AccessReportServiceImpl(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    private List<RepoDTO> fetchAllRepos(String org) {

        List<RepoDTO> allRepos = new ArrayList<>();
        int page = 1;

        while (true) {
            log.info("Fetching page: {}", page);

            List<RepoDTO> repos = gitHubClient.getRepositories(org, page).block();

            if (repos == null || repos.isEmpty()) {
                break;
            }

            allRepos.addAll(repos);
            page++;
        }

        return allRepos;
    }

    @Override
    public List<RepoDTO> getRepos(String org) {
        log.info("Fetching ALL repositories for org: {}", org);
        return fetchAllRepos(org);
    }
    @Override
    public List<UserDTO> getUsers(String org, String repo) {
        log.info("Fetching users for repo: {} in org: {}", repo, org);
        return gitHubClient.getCollaborators(org, repo).block();
    }

    @Override
    public AccessReportDTO generateReport(String org) {

        log.info("Generating access report for org: {}", org);

        List<RepoDTO> repos = fetchAllRepos(org);

        if (repos == null || repos.isEmpty()) {
            log.error("No repositories found for org: {}", org);
            throw new CustomException("No repositories found for org: " + org);
        }

        log.info("Total repositories fetched: {}", repos.size());

        Map<String, List<String>> userRepoMap = new ConcurrentHashMap<>();

        List<CompletableFuture<Void>> futures = repos.stream()
                .map(repo -> CompletableFuture.runAsync(() -> {

                    log.info("Processing repo: {}", repo.getName());

                    try {
                        List<UserDTO> users = gitHubClient
                                .getCollaborators(org, repo.getName())
                                .block();

                        if (users != null) {
                            for (UserDTO user : users) {
                                userRepoMap
                                        .computeIfAbsent(user.getLogin(), k -> new ArrayList<>())
                                        .add(repo.getName());
                            }
                        }

                    } catch (Exception ex) {
                        log.error("Error processing repo: {}", repo.getName(), ex);
                    }

                }))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        log.info("Access report generation completed for org: {}", org);

        return new AccessReportDTO(userRepoMap);
    }
}