package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.BookmarkRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.VideoBookmark;
import com.interactive_learning_portal.backend.coursemanagement.service.BookmarkService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @PostMapping
    public VideoBookmark addBookmark(@RequestBody BookmarkRequestDTO request) {
        return bookmarkService.addBookmark(request);
    }

    @GetMapping("/{userId}")
    public List<VideoBookmark> getUserBookmarks(@PathVariable Long userId) {
        return bookmarkService.getUserBookmarks(userId);
    }

    @DeleteMapping
    public void removeBookmark(@RequestParam Long userId,
                               @RequestParam Long videoId) {

        bookmarkService.removeBookmark(userId, videoId);
    }
}