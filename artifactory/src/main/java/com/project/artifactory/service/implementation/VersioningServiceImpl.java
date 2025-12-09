package com.project.artifactory.service.implementation;

import com.project.artifactory.exception.AlreadyExistException;
import com.project.artifactory.repository.ArtifactRepository;
import com.project.artifactory.service.VersioningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VersioningServiceImpl implements VersioningService {

    private final ArtifactRepository artifactRepository;

    @Override
    public String createVersion(String artifactName, String requestedVersion) {

        if (requestedVersion == null || requestedVersion.isBlank()) {
            return generateNextVersion(artifactName);
        }

        if (versionExists(artifactName, requestedVersion)) {
            throw new AlreadyExistException(
                    "Version " + requestedVersion + " already exists for artifact " + artifactName);
        }

        return requestedVersion;
    }

    @Override
    public boolean versionExists(String artifactName, String version) {
        return artifactRepository.existsByNameAndVersion(artifactName, version);
    }

    @Override
    public String getLatestVersion(String artifactName) {
        return artifactRepository.findLatestVersionByName(artifactName)
                .orElse(null);
    }

    @Override
    public List<String> getAllVersions(String artifactName) {
        return artifactRepository.findVersionsByName(artifactName);
    }

    @Override
    public String generateNextVersion(String artifactName) {
        String latest = getLatestVersion(artifactName);

        if (latest == null) {
            return "1.0.0";
        }

        return incrementPatch(latest);
    }

    private String incrementPatch(String version) {
        try {
            String[] parts = version.split("\\.");
            int major = Integer.parseInt(parts[0]);
            int minor = Integer.parseInt(parts[1]);
            int patch = Integer.parseInt(parts[2]);

            patch++;
            return major + "." + minor + "." + patch;

        } catch (Exception ex) {
            return version + ".1";
        }
    }
}

