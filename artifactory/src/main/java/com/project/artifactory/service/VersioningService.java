package com.project.artifactory.service;

import java.util.List;

public interface VersioningService {

    String createVersion(String artifactName, String requestedVersion);

    boolean versionExists(String artifactName, String version);

    String getLatestVersion(String artifactName);

    List<String> getAllVersions(String artifactName);

    String generateNextVersion(String artifactName);

}
