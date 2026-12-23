package com.vsk.roadmap.repository;
import com.vsk.roadmap.domain.RoadmapTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface RoadmapTrackRepository extends JpaRepository<RoadmapTrack,UUID> {
  List<RoadmapTrack> findAllByOrderByDisplayOrderAsc();
  Optional<RoadmapTrack> findBySlug(String slug);
}
