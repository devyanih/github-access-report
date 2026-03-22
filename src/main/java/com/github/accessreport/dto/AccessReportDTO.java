package com.github.accessreport.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class AccessReportDTO {
    private Map<String, List<String>> userRepoMap;
}