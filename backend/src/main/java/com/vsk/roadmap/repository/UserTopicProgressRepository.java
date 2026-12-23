package com.vsk.roadmap.repository;
import com.vsk.roadmap.domain.UserTopicProgress;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface UserTopicProgressRepository extends JpaRepository<UserTopicProgress,UUID> {
  Optional<UserTopicProgress> findByUser_IdAndTopic_Id(UUID userId,UUID topicId);
  List<UserTopicProgress> findByUser_IdOrderByUpdatedAtDesc(UUID userId,Pageable pageable);
  List<UserTopicProgress> findByUser_Id(UUID userId);
}
