/**
 * Service layer for handling file storage operations related to doubts.
 *
 * Responsibilities:
 * - Save uploaded files to a designated local directory on disk.
 * - Generate unique filenames to avoid collisions.
 * - Provide URL paths that the frontend can use directly for displaying or downloading files.
 * - Load and resolve file paths for serving via controller.
 * - Delete files when no longer needed.
 *
 * Key operations:
 *
 * 1. `storeFile(MultipartFile file)`:
 *    - Saves the uploaded file to the configured `uploadDir`.
 *    - Generates a unique filename using UUID while preserving the file extension.
 *    - Returns a frontend-usable URL (e.g., "/api/files/abc.jpg").
 *    - Ensures the target directory exists.
 *    - Logs file storage events.
 *
 * 2. `loadFile(String fileName)`:
 *    - Resolves the disk path for a given filename.
 *    - Used by controllers to serve the actual file bytes.
 *
 * 3. `deleteFile(String fileUrl)`:
 *    - Deletes a stored file given its URL or filename.
 *    - Extracts the filename from the URL and removes it from disk.
 *    - Logs deletion events and warns if deletion fails.
 *
 * Notes:
 * - Default upload directory is `uploads/doubts` unless overridden via `file.upload-dir` property.
 * - Designed to integrate seamlessly with `FileController` for GET /api/files/{fileName}.
 * - Ensures file URLs returned to frontend are immediately usable without additional path concatenation.
 */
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
     * Saves the file to disk and returns a URL path the frontend can use directly.
     *
     * BUG FIX: Previously returned only the bare filename (e.g. "abc.jpg").
     * The frontend had no way to construct the download URL from that.
     * Now returns "/api/files/abc.jpg" so the DTO's fileUrl is immediately usable.
     *
     * FileController serves GET /api/files/{fileName} — this URL matches that route.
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

            // Return the full URL path — frontend can use this directly as <img src> or download link
            return "/api/files/" + fileName;

        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new RuntimeException("Could not store file: " + e.getMessage());
        }
    }

    /**
     * Resolves the disk Path for a given filename.
     * Used by FileController to serve the actual bytes.
     */
    public Path loadFile(String fileName) {
        return Paths.get(uploadDir).resolve(fileName).normalize();
    }

    /**
     * Deletes a stored file given its full URL path (e.g. "/api/files/abc.jpg").
     * Extracts the filename by taking the segment after the last "/".
     */
    public void deleteFile(String fileUrl) {
        try {
            // Works correctly whether fileUrl is "/api/files/abc.jpg" or just "abc.jpg"
            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            Path file = Paths.get(uploadDir).resolve(fileName);
            Files.deleteIfExists(file);
            log.info("Deleted file: {}", fileName);
        } catch (IOException e) {
            log.warn("Could not delete file: {}", fileUrl);
        }
    }
}