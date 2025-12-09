package com.project.artifactory.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BlobResponse {
    private Long id;
    private String sha256;
    private long size;
    private String mediaType;
}
