package com.project.artifactory.controller;

import com.project.artifactory.dto.ArtifactResponse;
import com.project.artifactory.dto.UploadMetaRequest;
import com.project.artifactory.service.ArtifactService;
import com.project.artifactory.service.implementation.StorageServiceImpl;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/artifact")
public class ArtifactController {

    private final ArtifactService artifactService;
    private final StorageServiceImpl storageService;

    public ArtifactController(ArtifactService artifactService, StorageServiceImpl storageService) {
        this.artifactService = artifactService;
        this.storageService = storageService;
    }

    /**
     * Upload endpoint:
     * - multipart form part 'meta' contains JSON metadata
     * - multipart form part 'file' contains binary
     */
    @PostMapping(path = "/upload")
    public ResponseEntity<ArtifactResponse> upload(
            @RequestPart("meta") @Valid UploadMetaRequest meta,
            @RequestPart("file") MultipartFile file,
            @RequestHeader(value = "X-Uploader", required = false) String uploader
    ) throws Exception {
        ArtifactResponse saved = artifactService.upload(meta, file, uploader == null ? "anonymous" : uploader);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws Exception {
        Resource resource = artifactService.download(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }


    @GetMapping("/artifacts")
    public ResponseEntity<Page<ArtifactResponse>> listAll(@PageableDefault(size = 10, page = 0, sort = {"name"}) Pageable pageable) {
        Page<ArtifactResponse> responses = artifactService.findAll(pageable);
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @GetMapping("/artifacts/checksum/{sha256}")
    public ArtifactResponse getByChecksum(@PathVariable String sha256) {
        return artifactService.findByChecksum(sha256);
    }

    @GetMapping("/blobs/{sha256}")
    public  ResponseEntity<InputStreamResource> downloadBlob(@PathVariable String sha256) throws Exception {
        InputStreamResource inputStreamResource = storageService.downloadBlob(sha256);
        String disposition = "attachment; filename=\"" + URLEncoder.encode(sha256, StandardCharsets.UTF_8) + "\"";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(inputStreamResource.contentLength())
                .body(new InputStreamResource(inputStreamResource));

    }

}
