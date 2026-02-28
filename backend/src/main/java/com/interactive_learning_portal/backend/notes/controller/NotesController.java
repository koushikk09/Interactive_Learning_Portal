package com.interactive_learning_portal.backend.notes.controller;

import com.interactive_learning_portal.backend.notes.dto.NoteRequest;
import com.interactive_learning_portal.backend.notes.dto.NoteResponse;
import com.interactive_learning_portal.backend.notes.service.NotesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NotesController {
    private final NotesService noteService;

    // CREATE NOTE
    @PostMapping("/{studentId}")
    public NoteResponse createNote(
            @PathVariable Long studentId,
            @RequestBody NoteRequest req) {

        return noteService.createNote(studentId, req);
    }

    // AUTO SAVE
    @PutMapping("/autosave/{noteId}")
    public NoteResponse autoSave(
            @PathVariable Long noteId,
            @RequestBody String content) {

        return noteService.autoSave(noteId, content);
    }

    // GET NOTES
    @GetMapping("/{studentId}")
    public List<NoteResponse> getNotes(@PathVariable Long studentId) {
        return noteService.getStudentNotes(studentId);
    }

    // UPDATE NOTE
    @PutMapping("/{noteId}")
    public NoteResponse update(
            @PathVariable Long noteId,
            @RequestBody NoteRequest req) {

        return noteService.updateNote(noteId, req);
    }

    // DELETE NOTE
    @DeleteMapping("/{noteId}")
    public void delete(@PathVariable Long noteId) {
        noteService.deleteNote(noteId);
    }

    // FAVORITE NOTE
    @PatchMapping("/favorite/{noteId}")
    public NoteResponse favorite(@PathVariable Long noteId) {
        return noteService.toggleFavorite(noteId);
    }
}
