package com.vsk.roadmap.controller;

import com.vsk.roadmap.dto.*;
import com.vsk.roadmap.service.*;
import jakarta.validation.Valid;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/v1/progress")
public class ProgressController {
  private final CurrentUserService users;
  private final RoadmapService roadmap;
  private final ProgressService progress;
  public ProgressController(CurrentUserService users,RoadmapService roadmap,ProgressService progress){
    this.users=users;this.roadmap=roadmap;this.progress=progress;
  }

  @GetMapping("/summary")
  public ProgressSummaryDto summary(@AuthenticationPrincipal Jwt jwt){return roadmap.summary(users.learningUserId(jwt));}

  @GetMapping("/analysis/topics")
  public List<TopicAnalysisDto> analysisTopics(@AuthenticationPrincipal Jwt jwt){
    return roadmap.analysisTopics(users.learningUserId(jwt));
  }

  @GetMapping("/tracks/{trackId}")
  public TrackDto trackProgress(@PathVariable UUID trackId,@AuthenticationPrincipal Jwt jwt){
    return roadmap.listTracks(users.learningUserId(jwt)).stream().filter(t->t.id().equals(trackId))
      .findFirst().orElseThrow(()->new java.util.NoSuchElementException("Track not found."));
  }

  @GetMapping("/modules/{moduleId}")
  public ModuleDto moduleProgress(@PathVariable UUID moduleId,@AuthenticationPrincipal Jwt jwt){
    return roadmap.getModule(moduleId,users.learningUserId(jwt));
  }

  @GetMapping("/topics/{topicId}")
  public TopicDto topicProgress(@PathVariable UUID topicId,@AuthenticationPrincipal Jwt jwt){
    return roadmap.getTopic(topicId,users.learningUserId(jwt),!"FATHER".equals(jwt.getClaimAsMap("app_metadata").get("vsk_role")));
  }

  @PreAuthorize("hasAuthority('ROLE_VSK')")
  @PutMapping("/topics/{topicId}")
  public ProgressDto update(@PathVariable UUID topicId,@Valid @RequestBody ProgressUpdateRequest request,@AuthenticationPrincipal Jwt jwt){
    return progress.update(users.resolve(jwt).getId(),topicId,request.status());
  }
}
