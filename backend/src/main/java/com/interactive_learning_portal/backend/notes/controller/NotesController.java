package com.interactive_learning_portal.backend.notes.controller;

import com.interactive_learning_portal.backend.notes.dto.NoteRequest;
import com.interactive_learning_portal.backend.notes.dto.NoteResponse;
import com.interactive_learning_portal.backend.notes.service.NotesService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.neo4j.Neo4jProperties;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NotesController {


    private final NotesService notesService;

    private String getEmail(Authentication auth) {
        return auth.getName(); // JWT username (email)
    }

    // CREATE NOTE
    @PostMapping
    public NoteResponse createNote(@RequestBody NoteRequest req,
                                   Authentication auth) {

        return notesService.createNote(req, getEmail(auth));
    }

    // AUTOSAVE
    @PutMapping("/{noteId}/autosave")
    public NoteResponse autoSave(@PathVariable Long noteId,
                                 @RequestBody String content,
                                 Authentication auth) {

        return notesService.autoSave(noteId, content, getEmail(auth));
    }

    // GET NOTES
    @GetMapping
    public List<NoteResponse> getNotes(Authentication auth) {

        return notesService.getNotes(getEmail(auth));
    }

    // UPDATE NOTE
    @PutMapping("/{noteId}")
    public NoteResponse update(@PathVariable Long noteId,
                               @RequestBody NoteRequest req,
                               Authentication auth) {

        return notesService.updateNote(noteId, req, getEmail(auth));
    }

    // DELETE NOTE
    @DeleteMapping("/{noteId}")
    public void delete(@PathVariable Long noteId,
                       Authentication auth) {

        notesService.deleteNote(noteId, getEmail(auth));
    }

    // FAVORITE
    @PatchMapping("/{noteId}/favorite")
    public NoteResponse favorite(@PathVariable Long noteId,
                                 Authentication auth) {

        return notesService.toggleFavorite(noteId, getEmail(auth));
    }
}
