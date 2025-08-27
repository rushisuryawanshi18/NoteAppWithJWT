package com.task.notesapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.task.notesapp.entity.Notes;
import com.task.notesapp.entity.User;
import com.task.notesapp.resopsitory.NoteRepository;
import com.task.notesapp.resopsitory.UserRepository;

@RestController
@RequestMapping("/notes")
public class NoteController {

	@Autowired
	private NoteRepository noteRepo;

	@Autowired
	private UserRepository userRepo;

	private User getCurrentUser() {
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		return userRepo.findByUsername(username).orElseThrow();
	}

	@PostMapping
	public Notes createNote(@RequestBody Notes note) {
		note.setUser(getCurrentUser());
		return noteRepo.save(note);
	}

	@GetMapping
	public List<Notes> getNotes() {
		return noteRepo.findByUser(getCurrentUser());
	}

	@PutMapping("/{id}")
	public ResponseEntity<Notes> updateNote(@PathVariable Long id, @RequestBody Notes updatedNote) {
		Notes note = noteRepo.findById(id).orElseThrow();
		if (!note.getUser().getId().equals(getCurrentUser().getId()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		note.setTitle(updatedNote.getTitle());
		note.setContent(updatedNote.getContent());
		return ResponseEntity.ok(noteRepo.save(note));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
		Notes note = noteRepo.findById(id).orElseThrow();
		if (!note.getUser().getId().equals(getCurrentUser().getId()))
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

		noteRepo.delete(note);
		return ResponseEntity.noContent().build();
	}

}
