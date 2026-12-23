package com.vsk.roadmap.dto;
import java.util.List;
public record ProgressSummaryDto(int totalTracks,int totalModules,int totalTopics,int completedTopics,
 int inProgressTopics,int notStartedTopics,int completionPercent,int totalCoreTopics,
 int completedCoreTopics,int coreCompletionPercent,List<TrackDto> tracks,
 List<RecentActivityDto> recentActivity,ContinueLearningDto continueLearning) {}
