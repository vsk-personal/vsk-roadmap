package com.vsk.roadmap.dto;
import java.util.List;
import java.util.UUID;
public record TrackDto(UUID id,String name,String slug,String description,int displayOrder,int moduleCount,
 int topicCount,int completedTopics,int remainingTopics,int progressPercent,int coreTopicCount,
 int coreCompletedTopics,int coreProgressPercent,List<ModuleDto> modules) {}
