package com.interactive_learning_portal.backend.doubtbot.service;

import com.interactive_learning_portal.backend.doubtbot.dto.DoubtAttachmentDTO;
import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment;
import com.interactive_learning_portal.backend.doubtbot.repository.DoubtAttachmentRepository;
import com.interactive_learning_portal.backend.doubtbot.repository.DoubtRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoubtAttachmentService {

    private final DoubtRepository doubtRepository;
    private final DoubtAttachmentRepository doubtAttachmentRepository;
    private final FileStorageService fileStorageService;

    /**
     * Stores a file on disk and creates the corresponding {@link DoubtAttachment} record.
     * If the DB save fails the file is deleted to prevent orphaned files.
     */
    @Transactional
    public DoubtAttachmentDTO uploadFile(MultipartFile file, Long doubtId) {

        log.info("Uploading file for doubt id: {}", doubtId);

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File must not be empty");
        }

        Doubt doubt = doubtRepository.findById(doubtId)
                .orElseThrow(() -> new RuntimeException("Doubt not found with id: " + doubtId));

        String filename = null;
        try {
            filename = fileStorageService.storeFile(file);

            DoubtAttachment attachment = new DoubtAttachment();
            attachment.setDoubt(doubt);
            attachment.setFileUrl("/api/files/download/" + filename);
            attachment.setFileType(file.getContentType());
            attachment.setFileSizeKb((int) (file.getSize() / 1024));
            attachment.setUploadedByStudent(true);

            attachment = doubtAttachmentRepository.save(attachment);
            log.info("Attachment saved with id: {}", attachment.getId());

            return convertToDTO(attachment);

        } catch (Exception e) {
            if (filename != null) {
                fileStorageService.deleteFile(filename);
            }
            log.error("Failed to upload file for doubt id: {}", doubtId, e);
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    // ── helpers ─────────────────────────────────────────────────────────────

    private DoubtAttachmentDTO convertToDTO(DoubtAttachment attachment) {
        return DoubtAttachmentDTO.builder()
                .id(attachment.getId())
                .doubtId(attachment.getDoubt().getId())
                .fileUrl(attachment.getFileUrl())
                .fileType(attachment.getFileType())
                .fileSizeKb(attachment.getFileSizeKb())
                .uploadedByStudent(attachment.getUploadedByStudent())
                .createdAt(attachment.getCreatedAt())
                .build();
    }
}