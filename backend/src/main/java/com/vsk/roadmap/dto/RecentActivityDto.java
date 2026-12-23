package com.vsk.roadmap.dto;
import java.time.Instant;
public record RecentActivityDto(String topicTitle,String status,Instant updatedAt,String trackName,String moduleName) {}
