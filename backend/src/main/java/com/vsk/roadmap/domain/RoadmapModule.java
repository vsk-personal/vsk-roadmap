package com.vsk.roadmap.domain;
import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="roadmap_modules")
public class RoadmapModule {
  @Id private UUID id;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="track_id", nullable=false) private RoadmapTrack track;
  @Column(nullable=false) private String name;
  @Column(nullable=false) private String slug;
  @Column(nullable=false) private String description;
  @Column(name="display_order", nullable=false) private int displayOrder;
  @Column(nullable=false) private String source;
  @Column(name="expected_topic_count", nullable=false) private int expectedTopicCount;
  protected RoadmapModule() {}
  public UUID getId(){return id;} public RoadmapTrack getTrack(){return track;} public String getName(){return name;}
  public String getSlug(){return slug;} public String getDescription(){return description;}
  public int getDisplayOrder(){return displayOrder;} public String getSource(){return source;}
  public int getExpectedTopicCount(){return expectedTopicCount;}
}
