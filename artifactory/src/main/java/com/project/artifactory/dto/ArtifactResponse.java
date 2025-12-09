package com.project.artifactory.dto;

import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ArtifactResponse {

    private Long id;
    private String name;
    private String version;
    private String repository;
    private String filename;
    private String sha256;
    private long size;
    private String uploader;
    private Instant createdAt;

}
