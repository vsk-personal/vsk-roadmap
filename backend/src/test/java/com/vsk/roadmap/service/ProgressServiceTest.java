package com.vsk.roadmap.service;

import com.vsk.roadmap.domain.*;
import com.vsk.roadmap.dto.ProgressDto;
import com.vsk.roadmap.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProgressServiceTest {
  private final UserProfileRepository profiles=mock(UserProfileRepository.class);
  private final RoadmapTopicRepository topics=mock(RoadmapTopicRepository.class);
  private final UserTopicProgressRepository progress=mock(UserTopicProgressRepository.class);
  private final ProgressService service=new ProgressService(profiles,topics,progress);

  @Test
  void savesACompletedStatusForTheAuthenticatedUserAndTopic(){
    UUID userId=UUID.randomUUID(),topicId=UUID.randomUUID();
    UserProfile user=mock(UserProfile.class);
    RoadmapTopic topic=mock(RoadmapTopic.class);
    UserTopicProgress row=mock(UserTopicProgress.class);
    when(profiles.findById(userId)).thenReturn(Optional.of(user));
    when(topics.findById(topicId)).thenReturn(Optional.of(topic));
    when(progress.findByUser_IdAndTopic_Id(userId,topicId)).thenReturn(Optional.of(row));
    when(progress.save(row)).thenReturn(row);
    when(row.getStatus()).thenReturn("COMPLETED");

    ProgressDto result=service.update(userId,topicId,"completed");

    assertEquals(topicId,result.topicId());
    assertEquals("COMPLETED",result.status());
    verify(row).setStatus("COMPLETED");
    verify(progress).save(row);
  }

  @Test
  void rejectsUnknownStatuses(){
    assertThrows(IllegalArgumentException.class,()->service.update(UUID.randomUUID(),UUID.randomUUID(),"DONE"));
    verifyNoInteractions(profiles,topics,progress);
  }

  @Test
  void rejectsUnknownTopics(){
    UUID userId=UUID.randomUUID(),topicId=UUID.randomUUID();
    when(profiles.findById(userId)).thenReturn(Optional.of(mock(UserProfile.class)));
    when(topics.findById(topicId)).thenReturn(Optional.empty());
    assertThrows(java.util.NoSuchElementException.class,()->service.update(userId,topicId,"IN_PROGRESS"));
    verify(progress,never()).save(any());
  }
}
