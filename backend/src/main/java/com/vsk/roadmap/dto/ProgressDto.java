package com.vsk.roadmap.dto;
import java.time.Instant;
import java.util.UUID;
public record ProgressDto(UUID topicId,String status,Instant startedAt,Instant completedAt,Instant updatedAt) {}
