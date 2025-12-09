package com.project.artifactory.service;

import com.project.artifactory.dto.ArtifactResponse;
import com.project.artifactory.dto.UploadMetaRequest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ArtifactService {
    ArtifactResponse upload(UploadMetaRequest meta, MultipartFile file, String uploader) throws Exception;
    Resource download(Long id) throws Exception;
    Page<ArtifactResponse> findAll(Pageable pageable);
    ArtifactResponse findByChecksum(String checksum);

}
