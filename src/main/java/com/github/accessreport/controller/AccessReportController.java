package com.github.accessreport.controller;

import com.github.accessreport.dto.AccessReportDTO;
import com.github.accessreport.dto.RepoDTO;
import com.github.accessreport.dto.UserDTO;
import com.github.accessreport.service.AccessReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/github")
public class AccessReportController {

    @Autowired
    private AccessReportService service;

    @GetMapping("/repos/{org}")
    public List<RepoDTO> getRepos(@PathVariable String org) {

        return service.getRepos(org);
    }
    @GetMapping("/users/{org}/{repo}")
    public List<UserDTO> getUsers(@PathVariable String org,
                                  @PathVariable String repo) {
        return service.getUsers(org, repo);
    }

    @GetMapping("/access-report/{org}")
    public AccessReportDTO getReport(@PathVariable String org) {

        return service.generateReport(org);
    }
}