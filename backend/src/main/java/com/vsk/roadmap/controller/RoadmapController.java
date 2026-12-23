package com.vsk.roadmap.controller;

import com.vsk.roadmap.dto.*;
import com.vsk.roadmap.service.CurrentUserService;
import com.vsk.roadmap.service.RoadmapService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class RoadmapController {
  private final RoadmapService roadmap;
  private final CurrentUserService users;
  public RoadmapController(RoadmapService roadmap,CurrentUserService users){this.roadmap=roadmap;this.users=users;}

  @GetMapping("/roadmaps")
  public List<TrackDto> listRoadmaps(@AuthenticationPrincipal Jwt jwt){return roadmap.listTracks(users.learningUserId(jwt));}

  @GetMapping("/roadmaps/{slug}")
  public TrackDto getRoadmap(@PathVariable String slug,@AuthenticationPrincipal Jwt jwt){return roadmap.getTrack(slug,users.learningUserId(jwt));}

  @GetMapping("/roadmaps/{slug}/modules")
  public List<ModuleDto> getRoadmapModules(@PathVariable String slug,@AuthenticationPrincipal Jwt jwt){
    return roadmap.getTrack(slug,users.learningUserId(jwt)).modules();
  }

  @GetMapping("/modules/{moduleId}")
  public ModuleDto getModule(@PathVariable UUID moduleId,@AuthenticationPrincipal Jwt jwt){return roadmap.getModule(moduleId,users.learningUserId(jwt));}

  @GetMapping("/modules/{moduleId}/topics")
  public List<TopicDto> getModuleTopics(@PathVariable UUID moduleId,@AuthenticationPrincipal Jwt jwt){
    return roadmap.getModuleTopics(moduleId,users.learningUserId(jwt));
  }

  @GetMapping("/topics")
  public List<TopicDto> listTopics(@AuthenticationPrincipal Jwt jwt){return roadmap.listTopics(users.learningUserId(jwt));}

  @GetMapping("/topics/search")
  public List<TopicDto> search(@RequestParam(required=false) String keyword,
      @RequestParam(required=false) String status,@AuthenticationPrincipal Jwt jwt){
    return roadmap.search(keyword,status,users.learningUserId(jwt));
  }

  @GetMapping("/topics/{topicId}")
  public TopicDto getTopic(@PathVariable UUID topicId,@AuthenticationPrincipal Jwt jwt){
    return roadmap.getTopic(topicId,users.learningUserId(jwt),!"FATHER".equals(jwt.getClaimAsMap("app_metadata").get("vsk_role")));
  }
}
