package com.vsk.roadmap.service;
import com.vsk.roadmap.domain.*;
import com.vsk.roadmap.dto.ProgressDto;
import com.vsk.roadmap.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.UUID;

@Service
public class ProgressService {
  private static final Set<String> STATUSES=Set.of("NOT_STARTED","IN_PROGRESS","COMPLETED");
  private final UserProfileRepository profiles;
  private final RoadmapTopicRepository topics;
  private final UserTopicProgressRepository progress;
  public ProgressService(UserProfileRepository profiles,RoadmapTopicRepository topics,UserTopicProgressRepository progress){
    this.profiles=profiles;this.topics=topics;this.progress=progress;
  }
  @Transactional
  public ProgressDto update(UUID userId,UUID topicId,String status){
    String normalized=status==null?"":status.trim().toUpperCase();
    if(!STATUSES.contains(normalized)) throw new IllegalArgumentException("Status must be NOT_STARTED, IN_PROGRESS or COMPLETED.");
    UserProfile user=profiles.findById(userId).orElseThrow(()->new IllegalStateException("User profile not initialized."));
    RoadmapTopic topic=topics.findById(topicId).orElseThrow(()->new java.util.NoSuchElementException("Topic not found."));
    UserTopicProgress row=progress.findByUser_IdAndTopic_Id(userId,topicId).orElseGet(()->new UserTopicProgress(user,topic,"NOT_STARTED"));
    row.setStatus(normalized);
    UserTopicProgress saved=progress.save(row);
    return new ProgressDto(topicId,saved.getStatus(),saved.getStartedAt(),saved.getCompletedAt(),saved.getUpdatedAt());
  }
}
