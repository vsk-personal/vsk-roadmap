package com.vsk.roadmap.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="roadmap_tracks")
public class RoadmapTrack {
  @Id private UUID id;
  @Column(nullable=false) private String name;
  @Column(nullable=false, unique=true) private String slug;
  @Column(nullable=false) private String description;
  @Column(name="display_order", nullable=false) private int displayOrder;
  @Column(name="created_at", nullable=false) private Instant createdAt;
  protected RoadmapTrack() {}
  public UUID getId(){return id;} public String getName(){return name;} public String getSlug(){return slug;}
  public String getDescription(){return description;} public int getDisplayOrder(){return displayOrder;}
}
