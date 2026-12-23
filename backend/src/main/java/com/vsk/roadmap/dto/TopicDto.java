package com.vsk.roadmap.dto;
import java.util.UUID;
public record TopicDto(UUID id,String title,String slug,String description,String learningObjective,
 String practiceTask,String priority,String difficulty,boolean optional,boolean legacy,int displayOrder,
 String resourceUrl,String source,String status) {}
