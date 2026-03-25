/**Emireddy Roshini - Doubt Clarification module (last updated : 15-03-2026)
 * FileController provides REST APIs for serving files stored on the server.
 *
 * This controller is responsible for retrieving and delivering files (such as
 * images, documents, or attachments) to clients via HTTP responses.
 *
 * CORE FUNCTIONALITY:
 *
 * 1. SERVE FILE:
 *    - Retrieves a file from the storage system using its filename.
 *    - Converts the file into a Resource object for HTTP response handling.
 *    - Automatically determines the file's content type (MIME type).
 *    - Returns the file in the response for inline viewing (e.g., images, PDFs).
 * ENDPOINT BASE PATH:
 *    /api/files
 */
package com.interactive_learning_portal.backend.doubtbot.controller;

import java.nio.file.Path;
import java.nio.file.Files;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.interactive_learning_portal.backend.doubtbot.service.FileStorageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    /**
     * Serves a stored file by filename.
     * GET /api/files/{fileName}
     */
    @GetMapping("/{fileName:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String fileName) {
        try {
            Path filePath = fileStorageService.loadFile(fileName);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(filePath);
            MediaType mediaType = (contentType == null || contentType.isBlank())
                    ? MediaType.APPLICATION_OCTET_STREAM
                    : MediaType.parseMediaType(contentType);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + resource.getFilename() + "\"")
                    .contentType(mediaType)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
