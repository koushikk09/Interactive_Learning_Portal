/** Author name: Emireddy Roshini
 * Service layer for handling file storage operations related to doubts.
 *
 * Responsibilities:
 * - Save uploaded files to a designated local directory on disk.
 * - Generate unique filenames to avoid collisions.
 * - Provide URL paths that the frontend can use directly for displaying or downloading files.
 * - Load and resolve file paths for serving via controller.
 * - Delete files when no longer needed.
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