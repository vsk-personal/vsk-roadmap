package com.vsk.roadmap.domain;
import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="roadmap_topics")
public class RoadmapTopic {
  @Id private UUID id;
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="module_id", nullable=false) private RoadmapModule module;
  @Column(nullable=false) private String title;
  @Column(nullable=false) private String slug;
  @Column(nullable=false, columnDefinition="text") private String description;
  @Column(name="learning_objective", nullable=false, columnDefinition="text") private String learningObjective;
  @Column(name="practice_task", nullable=false, columnDefinition="text") private String practiceTask;
  @Column(nullable=false) private String priority;
  @Column(nullable=false) private String difficulty;
  @Column(name="is_optional", nullable=false) private boolean optional;
  @Column(name="is_legacy", nullable=false) private boolean legacy;
  @Column(name="display_order", nullable=false) private int displayOrder;
  @Column(name="resource_url") private String resourceUrl;
  @Column(nullable=false) private String source;
  protected RoadmapTopic() {}
  public UUID getId(){return id;} public RoadmapModule getModule(){return module;} public String getTitle(){return title;}
  public String getSlug(){return slug;} public String getDescription(){return description;}
  public String getLearningObjective(){return learningObjective;} public String getPracticeTask(){return practiceTask;}
  public String getPriority(){return priority;} public String getDifficulty(){return difficulty;}
  public boolean isOptional(){return optional;} public boolean isLegacy(){return legacy;}
  public int getDisplayOrder(){return displayOrder;} public String getResourceUrl(){return resourceUrl;}
  public String getSource(){return source;}
}
