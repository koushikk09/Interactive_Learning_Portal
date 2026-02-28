package com.interactive_learning_portal.backend.notes.repository;

import com.interactive_learning_portal.backend.notes.entity.Notes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotesRepository extends JpaRepository<Notes, Long> {

    List<Notes> findByStudentId(Long studentId);

    List<Notes> findByStudentIdAndVideoId(Long studentId, Long videoId);

    List<Notes> findByStudentIdAndIsFavoriteTrue(Long studentId);
}
