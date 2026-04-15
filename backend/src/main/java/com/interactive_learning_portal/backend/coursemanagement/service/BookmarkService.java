package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.coursemanagement.dto.BookmarkRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.VideoBookmark;
import com.interactive_learning_portal.backend.coursemanagement.repository.BookmarkRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final StudentRepository studentRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository,StudentRepository studentRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.studentRepository=studentRepository;
    }

    // Add Bookmark
    public VideoBookmark addBookmark(BookmarkRequestDTO request) {

        // Step 1: Fetch Student
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Step 2: Extract userId
        Long userId = student.getUser().getId();

        // Step 3: Existing logic (UNCHANGED)
        return bookmarkRepository
                .findByUserIdAndVideoId(userId, request.getVideoId())
                .orElseGet(() ->
                        bookmarkRepository.save(
                                new VideoBookmark(
                                        userId,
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
    public void removeBookmark(Long studentId, Long videoId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Long userId = student.getUser().getId();

        bookmarkRepository
                .findByUserIdAndVideoId(userId, videoId)
                .ifPresent(bookmarkRepository::delete);
    }
}