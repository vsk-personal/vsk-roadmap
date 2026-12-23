package com.vsk.roadmap.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="user_topic_progress", uniqueConstraints=@UniqueConstraint(name="uq_user_topic_progress",columnNames={"user_id","topic_id"}))
public class UserTopicProgress {
  @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false) private UserProfile user;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="topic_id",nullable=false) private RoadmapTopic topic;
  @Column(nullable=false) private String status;
  @Column(name="started_at") private Instant startedAt;
  @Column(name="completed_at") private Instant completedAt;
  @Column(name="updated_at",nullable=false) private Instant updatedAt;
  protected UserTopicProgress() {}
  public UserTopicProgress(UserProfile user,RoadmapTopic topic,String status){this.user=user;this.topic=topic;this.updatedAt=Instant.now();setStatus(status);}
  public UUID getId(){return id;} public UserProfile getUser(){return user;} public RoadmapTopic getTopic(){return topic;}
  public String getStatus(){return status;} public Instant getStartedAt(){return startedAt;}
  public Instant getCompletedAt(){return completedAt;} public Instant getUpdatedAt(){return updatedAt;}
  public void setStatus(String status){this.status=status;this.updatedAt=Instant.now();
    if("NOT_STARTED".equals(status)){this.startedAt=null;this.completedAt=null;}
    else {if(this.startedAt==null)this.startedAt=Instant.now();this.completedAt="COMPLETED".equals(status)?Instant.now():null;}
  }
}
