package com.vsk.roadmap.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
public record NoteRequest(@NotNull @Size(max=50000) String content) {}
