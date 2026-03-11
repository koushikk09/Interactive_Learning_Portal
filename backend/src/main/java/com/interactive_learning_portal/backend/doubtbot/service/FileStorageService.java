package com.interactive_learning_portal.backend.doubtbot.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FileStorageService {

    @Value("${file.upload-dir:uploads/doubts}")
    private String uploadDir;

    /**
     * Saves file to disk and returns only the filename.
     */
    public String storeFile(MultipartFile file) {
        try {

            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);

            String originalName = file.getOriginalFilename();
            String extension = "";

            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID().toString() + extension;

            Path target = dir.resolve(fileName);

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            log.info("Stored file: {}", fileName);

            // IMPORTANT: return only filename
            return fileName;

        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new RuntimeException("Could not store file: " + e.getMessage());
        }
    }

    /**
     * Returns the Path for serving a stored file.
     */
    public Path loadFile(String fileName) {
        return Paths.get(uploadDir).resolve(fileName).normalize();
    }

    /**
     * Delete stored file
     */
    public void deleteFile(String fileUrl) {
        try {

            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);

            Path file = Paths.get(uploadDir).resolve(fileName);

            Files.deleteIfExists(file);

        } catch (IOException e) {
            log.warn("Could not delete file: {}", fileUrl);
        }
    }
}