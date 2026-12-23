package com.vsk.roadmap.dto;
import java.time.Instant;
import java.util.UUID;
public record NoteDto(UUID id,UUID topicId,String topicTitle,String content,Instant updatedAt) {}
