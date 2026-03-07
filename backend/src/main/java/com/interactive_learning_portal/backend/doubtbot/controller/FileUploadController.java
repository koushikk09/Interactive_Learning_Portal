package com.interactive_learning_portal.backend.doubtbot.controller;

import com.interactive_learning_portal.backend.doubtbot.dto.ApiResponse;
import com.interactive_learning_portal.backend.doubtbot.dto.DoubtAttachmentDTO;
import com.interactive_learning_portal.backend.doubtbot.service.DoubtAttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/doubts/files")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class FileUploadController {

    private final DoubtAttachmentService doubtAttachmentService;

    // ── Upload ────────────────────────────────────────────────────────────────

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<DoubtAttachmentDTO>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("doubtId") Long doubtId) {

        log.info("POST /api/doubts/files/upload - Uploading file for doubt: {}", doubtId);
        try {
            DoubtAttachmentDTO dto = doubtAttachmentService.uploadFile(file, doubtId);
            return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", dto));
        } catch (RuntimeException e) {
            log.error("Business error while uploading file", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error uploading file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to upload file"));
        }
    }

    // ── Download ──────────────────────────────────────────────────────────────

    /**
     * Serves a previously uploaded file.
     * The {@code filename} path variable must match the value stored in
     * {@link com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment#getFileUrl()}.
     */
    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {

        log.info("GET /api/doubts/files/download/{}", filename);
        try {
            Path filePath = Paths.get("uploads").resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            log.error("Malformed URL for file: {}", filename, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}