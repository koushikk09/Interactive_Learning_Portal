/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Admin controller for managing hierarchy data (topics, chapters) for test creation
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.coursemanagement.dto.TopicResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ChapterResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.TopicService;
import com.interactive_learning_portal.backend.coursemanagement.service.ChapterService;
import com.interactive_learning_portal.backend.testgeneration.security.AdminAuthGuard;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/hierarchy")
public class AdminHierarchyController {

    private final AdminAuthGuard adminAuthGuard;
    private final TopicService topicService;
    private final ChapterService chapterService;

    public AdminHierarchyController(AdminAuthGuard adminAuthGuard,
                                   TopicService topicService,
                                   ChapterService chapterService) {
        this.adminAuthGuard = adminAuthGuard;
        this.topicService = topicService;
        this.chapterService = chapterService;
    }

    @GetMapping("/subjects/{subjectId}/topics")
    public List<TopicResponseDTO> getTopicsBySubject(HttpServletRequest request, @PathVariable Long subjectId) {
        adminAuthGuard.requireAdmin(request);
        return topicService.getTopicsBySubject(subjectId);
    }

    @GetMapping("/topics/{topicId}/chapters")
    public List<ChapterResponseDTO> getChaptersByTopic(HttpServletRequest request, @PathVariable Long topicId) {
        adminAuthGuard.requireAdmin(request);
        return chapterService.getChaptersByTopic(topicId);
    }
}
