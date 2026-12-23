package com.vsk.roadmap.repository;
import com.vsk.roadmap.domain.RoadmapTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface RoadmapTopicRepository extends JpaRepository<RoadmapTopic,UUID> {
  List<RoadmapTopic> findByModule_IdOrderByDisplayOrderAsc(UUID moduleId);
}
