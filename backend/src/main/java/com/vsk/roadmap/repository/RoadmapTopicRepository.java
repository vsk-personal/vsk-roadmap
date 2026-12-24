package com.vsk.roadmap.repository;
import com.vsk.roadmap.domain.RoadmapTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;
public interface RoadmapTopicRepository extends JpaRepository<RoadmapTopic,UUID> {
  List<RoadmapTopic> findByModule_IdOrderByDisplayOrderAsc(UUID moduleId);
  @Query("select t from RoadmapTopic t join fetch t.module m join fetch m.track order by m.track.displayOrder, m.displayOrder, t.displayOrder")
  List<RoadmapTopic> findAllWithModuleAndTrack();
}
