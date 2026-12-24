package com.vsk.roadmap.repository;
import com.vsk.roadmap.domain.RoadmapModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;
public interface RoadmapModuleRepository extends JpaRepository<RoadmapModule,UUID> {
  List<RoadmapModule> findByTrack_IdOrderByDisplayOrderAsc(UUID trackId);
  @Query("select m from RoadmapModule m join fetch m.track order by m.track.displayOrder, m.displayOrder")
  List<RoadmapModule> findAllWithTrack();
}
