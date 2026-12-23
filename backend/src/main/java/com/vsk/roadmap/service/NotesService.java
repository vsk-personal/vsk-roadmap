package com.vsk.roadmap.service;
import com.vsk.roadmap.domain.*;
import com.vsk.roadmap.dto.NoteDto;
import com.vsk.roadmap.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class NotesService {
  private final UserProfileRepository profiles;
  private final RoadmapTopicRepository topics;
  private final UserTopicNoteRepository notes;
  public NotesService(UserProfileRepository profiles,RoadmapTopicRepository topics,UserTopicNoteRepository notes){
    this.profiles=profiles;this.topics=topics;this.notes=notes;
  }
  @Transactional(readOnly=true)
  public NoteDto get(UUID userId,UUID topicId){
    return notes.findByUser_IdAndTopic_Id(userId,topicId).map(this::dto).orElse(null);
  }
  @Transactional
  public NoteDto save(UUID userId,UUID topicId,String content){
    UserProfile user=profiles.findById(userId).orElseThrow(()->new IllegalStateException("User profile not initialized."));
    RoadmapTopic topic=topics.findById(topicId).orElseThrow(()->new NoSuchElementException("Topic not found."));
    UserTopicNote note=notes.findByUser_IdAndTopic_Id(userId,topicId)
      .orElseGet(()->new UserTopicNote(user,topic,content));
    note.setContent(content);
    return dto(notes.save(note));
  }
  @Transactional
  public NoteDto update(UUID userId,UUID noteId,String content){
    UserTopicNote note=notes.findByIdAndUser_Id(noteId,userId).orElseThrow(()->new NoSuchElementException("Note not found."));
    note.setContent(content);
    return dto(notes.save(note));
  }
  @Transactional
  public void delete(UUID userId,UUID noteId){
    UserTopicNote note=notes.findByIdAndUser_Id(noteId,userId).orElseThrow(()->new NoSuchElementException("Note not found."));
    notes.delete(note);
  }
  @Transactional(readOnly=true)
  public List<NoteDto> list(UUID userId){return notes.findByUser_IdOrderByUpdatedAtDesc(userId).stream().map(this::dto).toList();}
  private NoteDto dto(UserTopicNote n){return new NoteDto(n.getId(),n.getTopic().getId(),n.getTopic().getTitle(),n.getContent(),n.getUpdatedAt());}
}
