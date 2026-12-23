package com.vsk.roadmap.dto;
import jakarta.validation.constraints.NotBlank;
public record ProgressUpdateRequest(@NotBlank String status) {}
