package com.interactive_learning_portal.backend.notes.service;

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
    private final NotesRepository noteRepository;

    // CREATE NOTE
    public NoteResponse createNote(Long studentId, NoteRequest req) {

        Notes note = Notes.builder()
                .studentId(studentId)
                .videoId(req.getVideoId())
                .topicId(req.getTopicId())
                .videoTimestamp(req.getVideoTimestamp())
                .title(req.getTitle())
                .content(req.getContent())
                .build();

        noteRepository.save(note);

        return map(note);
    }

    // AUTO SAVE (LIVE + VIDEO)
    public NoteResponse autoSave(Long noteId, String content) {

        Notes note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        note.setContent(content);

        noteRepository.save(note);

        return map(note);
    }

    // GET STUDENT NOTES
    public List<NoteResponse> getStudentNotes(Long studentId) {

        return noteRepository.findByStudentId(studentId)
                .stream()
                .map(this::map)
                .toList();
    }

    // UPDATE NOTE
    public NoteResponse updateNote(Long noteId, NoteRequest req) {

        Notes note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        note.setTitle(req.getTitle());
        note.setContent(req.getContent());
        note.setVideoTimestamp(req.getVideoTimestamp());

        noteRepository.save(note);

        return map(note);
    }

    // DELETE NOTE
    public void deleteNote(Long noteId) {
        noteRepository.deleteById(noteId);
    }

    // FAVORITE ⭐
    public NoteResponse toggleFavorite(Long noteId) {

        Notes note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        note.setIsFavorite(!note.getIsFavorite());

        noteRepository.save(note);

        return map(note);
    }

    private NoteResponse map(Notes n) {
        return NoteResponse.builder()
                .id(n.getId())
                .title(n.getTitle())
                .content(n.getContent())
                .videoId(n.getVideoId())
                .topicId(n.getTopicId())
                .videoTimestamp(n.getVideoTimestamp())
                .isFavorite(n.getIsFavorite())
                .updatedAt(n.getUpdatedAt())
                .build();
    }
}
