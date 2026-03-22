package com.github.accessreport.service;

import com.github.accessreport.dto.AccessReportDTO;
import com.github.accessreport.dto.RepoDTO;
import com.github.accessreport.dto.UserDTO;

import java.util.List;

public interface AccessReportService {
    List<RepoDTO> getRepos(String org);
    List<UserDTO> getUsers(String org, String repo);
    AccessReportDTO generateReport(String org);
}
