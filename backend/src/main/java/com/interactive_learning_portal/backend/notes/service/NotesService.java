package com.interactive_learning_portal.backend.notes.service;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import com.interactive_learning_portal.backend.notes.dto.NoteRequest;
import com.interactive_learning_portal.backend.notes.dto.NoteResponse;
import com.interactive_learning_portal.backend.notes.entity.Notes;
import com.interactive_learning_portal.backend.notes.repository.NotesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotesService {

    private final NotesRepository notesRepo;
    private final UserRepository usersRepo;

    // CREATE NOTE
    public NoteResponse createNote(NoteRequest req, String email) {

        User user = usersRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notes note = Notes.builder()
                .title(req.getTitle())
                .content(req.getContent())
                .type(req.getType())
                .videoId(req.getVideoId())
                .topicId(req.getTopicId())
                .videoTimestamp(req.getVideoTimestamp())
                .sessionId(req.getSessionId())
                .user(user)
                .isFavorite(false)
                .build();

        return map(notesRepo.save(note));
    }

    // AUTOSAVE (SAFE)
    public NoteResponse autoSave(Long noteId, String content, String email) {

        Notes note = getUserNote(noteId, email);

        note.setContent(content);

        return map(notesRepo.save(note));
    }

    // GET NOTES
    public List<NoteResponse> getNotes(String email) {

        return notesRepo.findByUserEmail(email)
                .stream()
                .map(this::map)
                .toList();
    }

    // UPDATE NOTE
    public NoteResponse updateNote(Long noteId, NoteRequest req, String email) {

        Notes note = getUserNote(noteId, email);

        note.setTitle(req.getTitle());
        note.setContent(req.getContent());
        note.setType(req.getType());
        note.setVideoId(req.getVideoId());
        note.setTopicId(req.getTopicId());
        note.setVideoTimestamp(req.getVideoTimestamp());
        note.setSessionId(req.getSessionId());

        return map(notesRepo.save(note));
    }

    // DELETE NOTE
    public void deleteNote(Long noteId, String email) {

        Notes note = getUserNote(noteId, email);

        notesRepo.delete(note);
    }

    // FAVORITE TOGGLE
    public NoteResponse toggleFavorite(Long noteId, String email) {

        Notes note = getUserNote(noteId, email);

        note.setIsFavorite(!Boolean.TRUE.equals(note.getIsFavorite()));

        return map(notesRepo.save(note));
    }

    // COMMON SAFE METHOD (BEST PRACTICE)
    private Notes getUserNote(Long noteId, String email) {
        return notesRepo.findByIdAndUserEmail(noteId, email)
                .orElseThrow(() -> new RuntimeException("Note not found"));
    }

    // MAPPER

    private NoteResponse map(Notes n) {
        return NoteResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .content(n.getContent())
                .type(n.getType())
                .videoId(n.getVideoId())
                .topicId(n.getTopicId())
                .videoTimestamp(n.getVideoTimestamp())
                .sessionId(n.getSessionId())
                .isFavorite(n.getIsFavorite())
                .createdAt(n.getCreatedAt())
                .updatedAt(n.getUpdatedAt())
                .build();
    }
}
