package com.project.artifactory.service.implementation;

import com.project.artifactory.dto.ArtifactResponse;
import com.project.artifactory.dto.UploadMetaRequest;
import com.project.artifactory.entity.Artifact;
import com.project.artifactory.entity.Blob;
import com.project.artifactory.exception.AlreadyExistException;
import com.project.artifactory.exception.NotFoundException;
import com.project.artifactory.repository.ArtifactRepository;
import com.project.artifactory.repository.BlobRepository;
import com.project.artifactory.service.ArtifactService;
import com.project.artifactory.service.VersioningService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
//@Slf4j
@RequiredArgsConstructor
@Service
public class ArtifactServiceImpl implements ArtifactService {

    private final StorageServiceImpl storageService;
    private final ArtifactRepository artifactRepository;
    private final BlobRepository blobRepository;
    private final ModelMapper modelMapper;
    private final VersioningService versioningService;

    @Override
    public ArtifactResponse upload(UploadMetaRequest meta, MultipartFile file, String uploader) throws Exception {
        String version = versioningService.createVersion(meta.getName(), meta.getVersion());

        Blob blob = storageService.store(file);
        System.out.print("Uploading Object with name: "+ meta.getFilename());

        artifactRepository.findByRepositoryAndNameAndVersionAndFilename(
                meta.getRepository(), meta.getName(), version, meta.getFilename()
        ).ifPresent(existing -> {
            throw new AlreadyExistException("Artifact already exists and repository is immutable by default");
        });

        Artifact art = new Artifact();
        art.setName(meta.getName());
        art.setVersion(version);
        art.setRepository(meta.getRepository());
        art.setFilename(meta.getFilename());
        art.setUploader(uploader);
        art.setSha256(blob.getSha256());
        art.setSize(blob.getSize());
        art.setCreatedAt(Instant.now());

        artifactRepository.save(art);
        System.out.println("Artifact uploaded successfully: "+ art.getFilename());
        return modelMapper.map(art, ArtifactResponse.class);
    }

    @Override
    public Resource download(Long id) throws Exception {
        Blob blob = blobRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Blob not found for id: " + id));

        Path path = Paths.get(blob.getLocalPath());
        ensureExists(path);

        return buildResource(blob, path);
    }

    private void ensureExists(Path path) {
        if (!Files.exists(path)) {
            throw new RuntimeException("Blob file missing on disk: " + path);
        }
    }

    private Resource buildResource(Blob blob, Path path) throws IOException {
        return new InputStreamResource(Files.newInputStream(path)) {
            @Override
            public long contentLength() throws IOException {
                return blob.getSize();
            }

            @Override
            public String getFilename() {
                return blob.getSha256();
            }
        };
    }

    @Override
    public Page<ArtifactResponse> findAll(Pageable pageable) {
        Page<Artifact> artifactList= artifactRepository.findAll(pageable);
        return artifactList.map(art -> modelMapper.map(art, ArtifactResponse.class));
    }

    @Override
    public ArtifactResponse findByChecksum(String checksum) {
        Artifact artifact = artifactRepository.findBySha256(checksum)
                .orElseThrow(() -> new RuntimeException("Artifact metadata not found for checksum: " + checksum));
        return modelMapper.map(artifact, ArtifactResponse.class);
    }
}
