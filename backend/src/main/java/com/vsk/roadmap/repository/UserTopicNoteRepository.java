package com.vsk.roadmap.repository;
import com.vsk.roadmap.domain.UserTopicNote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface UserTopicNoteRepository extends JpaRepository<UserTopicNote,UUID> {
  Optional<UserTopicNote> findByUser_IdAndTopic_Id(UUID userId,UUID topicId);
  Optional<UserTopicNote> findByIdAndUser_Id(UUID noteId,UUID userId);
  List<UserTopicNote> findByUser_IdOrderByUpdatedAtDesc(UUID userId);
}
