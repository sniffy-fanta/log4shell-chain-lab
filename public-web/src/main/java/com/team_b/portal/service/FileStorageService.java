package com.team_b.portal.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Objects;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public StoredFile store(MultipartFile file) throws IOException {
        String originalFilename = StringUtils.cleanPath(
                Objects.requireNonNull(file.getOriginalFilename())
        );

        if (originalFilename.contains("..")) {
            throw new IllegalArgumentException("잘못된 파일명입니다.");
        }

        String extension = "";
        int dotIndex = originalFilename.lastIndexOf(".");
        if (dotIndex != -1) {
            extension = originalFilename.substring(dotIndex);
        }

        String storedFilename = UUID.randomUUID() + extension;

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        Path targetPath = uploadPath.resolve(storedFilename).normalize();

        if (!targetPath.startsWith(uploadPath)) {
            throw new IllegalArgumentException("잘못된 저장 경로입니다.");
        }

        file.transferTo(targetPath.toFile());

        return new StoredFile(originalFilename, storedFilename);
    }

    public Path load(String storedFilename) {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        return uploadPath.resolve(storedFilename).normalize();
    }

    public void delete(String storedFilename) {
        if (storedFilename == null || storedFilename.isBlank()) {
            return;
        }

        try {
            Files.deleteIfExists(load(storedFilename));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static class StoredFile {
        private final String originalFilename;
        private final String storedFilename;

        public StoredFile(String originalFilename, String storedFilename) {
            this.originalFilename = originalFilename;
            this.storedFilename = storedFilename;
        }

        public String getOriginalFilename() {
            return originalFilename;
        }

        public String getStoredFilename() {
            return storedFilename;
        }
    }
}