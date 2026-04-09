package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.LiveClassLookupResponse;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassLookupService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/live-classes/lookups")
@CrossOrigin
public class LiveClassLookupController {

    private final LiveClassLookupService lookupService;

    public LiveClassLookupController(LiveClassLookupService lookupService) {
        this.lookupService = lookupService;
    }

    @GetMapping
    public LiveClassLookupResponse getLookups(
            @RequestParam(value = "courseIds", required = false) String courseIds,
            @RequestParam(value = "subjectIds", required = false) String subjectIds,
            @RequestParam(value = "userIds", required = false) String userIds
    ) {
        return lookupService.buildLookup(
                parseIds(courseIds),
                parseIds(subjectIds),
                parseIds(userIds)
        );
    }

    private List<Long> parseIds(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }
}
