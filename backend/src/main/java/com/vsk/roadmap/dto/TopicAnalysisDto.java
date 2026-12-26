package com.vsk.roadmap.dto;

import java.time.Instant;
import java.util.UUID;

public record TopicAnalysisDto(
  UUID id,
  String title,
  String trackName,
  String trackSlug,
  String moduleName,
  String priority,
  String difficulty,
  boolean optional,
  String status,
  Instant startedAt,
  Instant completedAt,
  Instant updatedAt
) {}
