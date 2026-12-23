package com.vsk.roadmap.dto;
import java.util.List;
import java.util.UUID;
public record ModuleDto(UUID id,String name,String slug,String description,int displayOrder,String source,
 int expectedTopicCount,int topicCount,int completedTopics,int requiredTopicCount,int requiredCompletedTopics,
 int coreTopicCount,int coreCompletedTopics,int progressPercent,String status,List<TopicDto> topics) {}
