package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.BookmarkRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.VideoBookmark;
import com.interactive_learning_portal.backend.coursemanagement.repository.BookmarkRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository) {
        this.bookmarkRepository = bookmarkRepository;
    }

    // Add Bookmark
    public VideoBookmark addBookmark(BookmarkRequestDTO request) {

        return bookmarkRepository
                .findByUserIdAndVideoId(request.getUserId(), request.getVideoId())
                .orElseGet(() ->
                        bookmarkRepository.save(
                                new VideoBookmark(
                                        request.getUserId(),
                                        request.getVideoId()
                                )
                        )
                );
    }

    // Get Bookmarks of a User
    public List<VideoBookmark> getUserBookmarks(Long userId) {
        return bookmarkRepository.findByUserId(userId);
    }

    // Remove Bookmark
    public void removeBookmark(Long userId, Long videoId) {

        bookmarkRepository
                .findByUserIdAndVideoId(userId, videoId)
                .ifPresent(bookmarkRepository::delete);
    }
}