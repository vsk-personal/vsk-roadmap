package com.vsk.roadmap.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="user_topic_notes", uniqueConstraints=@UniqueConstraint(name="uq_user_topic_note",columnNames={"user_id","topic_id"}))
public class UserTopicNote {
  @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false) private UserProfile user;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="topic_id",nullable=false) private RoadmapTopic topic;
  @Column(nullable=false,columnDefinition="text") private String content;
  @Column(name="created_at",nullable=false) private Instant createdAt;
  @Column(name="updated_at",nullable=false) private Instant updatedAt;
  protected UserTopicNote() {}
  public UserTopicNote(UserProfile user,RoadmapTopic topic,String content){this.user=user;this.topic=topic;this.content=content;this.createdAt=Instant.now();this.updatedAt=Instant.now();}
  public UUID getId(){return id;} public UserProfile getUser(){return user;} public RoadmapTopic getTopic(){return topic;}
  public String getContent(){return content;} public Instant getUpdatedAt(){return updatedAt;}
  public void setContent(String content){this.content=content;this.updatedAt=Instant.now();}
}
