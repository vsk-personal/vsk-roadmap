package com.vsk.roadmap.controller;

import com.vsk.roadmap.dto.*;
import com.vsk.roadmap.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@PreAuthorize("hasAuthority('ROLE_VSK')")
@RequestMapping("/api/v1")
public class NotesController {
  private final CurrentUserService users;
  private final NotesService notes;
  public NotesController(CurrentUserService users,NotesService notes){this.users=users;this.notes=notes;}

  @GetMapping("/topics/{topicId}/notes")
  public ResponseEntity<NoteDto> get(@PathVariable UUID topicId,@AuthenticationPrincipal Jwt jwt){
    NoteDto note=notes.get(users.resolve(jwt).getId(),topicId);
    return note==null?ResponseEntity.noContent().build():ResponseEntity.ok(note);
  }

  @PostMapping("/topics/{topicId}/notes")
  public NoteDto save(@PathVariable UUID topicId,@Valid @RequestBody NoteRequest request,@AuthenticationPrincipal Jwt jwt){
    return notes.save(users.resolve(jwt).getId(),topicId,request.content());
  }

  @PutMapping("/notes/{noteId}")
  public NoteDto update(@PathVariable UUID noteId,@Valid @RequestBody NoteRequest request,@AuthenticationPrincipal Jwt jwt){
    return notes.update(users.resolve(jwt).getId(),noteId,request.content());
  }

  @DeleteMapping("/notes/{noteId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID noteId,@AuthenticationPrincipal Jwt jwt){notes.delete(users.resolve(jwt).getId(),noteId);}

  @GetMapping("/notes")
  public List<NoteDto> list(@AuthenticationPrincipal Jwt jwt){return notes.list(users.resolve(jwt).getId());}
}
