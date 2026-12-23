package com.vsk.roadmap.controller;

import com.vsk.roadmap.domain.UserProfile;
import com.vsk.roadmap.dto.*;
import com.vsk.roadmap.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
  private final CurrentUserService users;
  public UserController(CurrentUserService users){this.users=users;}
  @GetMapping("/me")
  public ProfileDto me(@AuthenticationPrincipal Jwt jwt){return dto(users.resolve(jwt));}
  @PreAuthorize("hasAuthority('ROLE_VSK')")
  @PutMapping("/me")
  public ProfileDto update(@Valid @RequestBody ProfileUpdateRequest request,@AuthenticationPrincipal Jwt jwt){
    UserProfile user=users.resolve(jwt);
    user=users.updateDisplayName(user.getId(),request.displayName());
    return dto(user);
  }
  private ProfileDto dto(UserProfile user){return new ProfileDto(user.getId(),user.getEmail(),user.getDisplayName());}
}
