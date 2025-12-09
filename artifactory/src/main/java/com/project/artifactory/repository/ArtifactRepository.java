package com.project.artifactory.repository;

import com.project.artifactory.entity.Artifact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface ArtifactRepository extends JpaRepository<Artifact, Long> {
    Optional<Artifact> findBySha256(String sha256);
    Optional<Artifact> findByRepositoryAndNameAndVersionAndFilename(String repository, String name, String version, String filename);
    Page<Artifact> findAll(Pageable pageable);
    boolean existsByNameAndVersion(String name, String version);

    @Query("SELECT a.version FROM Artifact a WHERE a.name = :name ORDER BY a.createdAt DESC LIMIT 1")
    Optional<String> findLatestVersionByName(@Param("name") String name);

    @Query("SELECT a.version FROM Artifact a WHERE a.name = :name ORDER BY a.version")
    List<String> findVersionsByName(@Param("name") String name);

}

