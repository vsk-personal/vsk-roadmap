package com.vsk.roadmap.service;

import com.vsk.roadmap.domain.UserTopicNote;
import com.vsk.roadmap.repository.*;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class NotesOwnershipTest {
  @Test
  void updateRequiresTheNoteToBelongToTheAuthenticatedUser(){
    UUID userId=UUID.randomUUID(),noteId=UUID.randomUUID();
    UserProfileRepository profiles=mock(UserProfileRepository.class);
    RoadmapTopicRepository topics=mock(RoadmapTopicRepository.class);
    UserTopicNoteRepository notes=mock(UserTopicNoteRepository.class);
    when(notes.findByIdAndUser_Id(noteId,userId)).thenReturn(Optional.empty());
    NotesService service=new NotesService(profiles,topics,notes);
    assertThrows(java.util.NoSuchElementException.class,()->service.update(userId,noteId,"private"));
    verify(notes,never()).save(any());
  }
}
