package com.interactive_learning_portal.backend.notes.repository;

import com.interactive_learning_portal.backend.notes.entity.Notes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotesRepository extends JpaRepository<Notes, Long> {

    List<Notes> findByUserEmail(String email);

    // For security (update/delete)
    Optional<Notes> findByIdAndUserEmail(Long id, String email);

    // Video-based notes
    List<Notes> findByUserEmailAndVideoId(String email, Long videoId);

    // Favorite notes
    List<Notes> findByUserEmailAndIsFavoriteTrue(String email);
}
