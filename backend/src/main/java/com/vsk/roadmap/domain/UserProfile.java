package com.vsk.roadmap.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="user_profiles")
public class UserProfile {
  @Id private UUID id;
  @Column(name="display_name") private String displayName;
  @Column(nullable=false) private String email;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="last_accessed_topic_id") private RoadmapTopic lastAccessedTopic;
  @Column(name="last_accessed_at") private Instant lastAccessedAt;
  @Column(name="created_at", nullable=false) private Instant createdAt;
  @Column(name="updated_at", nullable=false) private Instant updatedAt;
  protected UserProfile() {}
  public UserProfile(UUID id,String email){this.id=id;this.email=email;this.createdAt=Instant.now();this.updatedAt=Instant.now();}
  public UUID getId(){return id;} public String getDisplayName(){return displayName;} public String getEmail(){return email;}
  public RoadmapTopic getLastAccessedTopic(){return lastAccessedTopic;} public Instant getLastAccessedAt(){return lastAccessedAt;}
  public void setDisplayName(String name){this.displayName=name;this.updatedAt=Instant.now();}
  public void setEmail(String email){this.email=email;this.updatedAt=Instant.now();}
  public void setLastAccessedTopic(RoadmapTopic topic){this.lastAccessedTopic=topic;this.lastAccessedAt=Instant.now();this.updatedAt=Instant.now();}
}
