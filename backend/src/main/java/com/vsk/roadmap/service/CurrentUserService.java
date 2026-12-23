package com.vsk.roadmap.service;

import com.vsk.roadmap.domain.RoadmapTopic;
import com.vsk.roadmap.domain.UserProfile;
import com.vsk.roadmap.repository.UserProfileRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CurrentUserService {
  private final UserProfileRepository profiles;
  public CurrentUserService(UserProfileRepository profiles){this.profiles=profiles;}

  @Transactional
  public UserProfile resolve(Jwt jwt){
    UUID id;
    try { id=UUID.fromString(jwt.getSubject()); }
    catch(IllegalArgumentException ex){throw new IllegalArgumentException("The authenticated subject is not a valid Supabase UUID.");}
    String email=jwt.getClaimAsString("email");
    if(email==null || email.isBlank()) email="user+"+id+"@supabase.local";
    final String resolvedEmail=email;
    UserProfile profile=profiles.findById(id).orElseGet(()->new UserProfile(id,resolvedEmail));
    profile.setEmail(resolvedEmail);
    return profiles.save(profile);
  }

  @Transactional
  public void recordLastAccessed(UUID userId,RoadmapTopic topic){
    UserProfile profile=profiles.findById(userId).orElseThrow();
    profile.setLastAccessedTopic(topic);
    profiles.save(profile);
  }

  @Transactional
  public UserProfile updateDisplayName(UUID userId,String displayName){
    UserProfile profile=profiles.findById(userId).orElseThrow();
    profile.setDisplayName(displayName);
    return profiles.save(profile);
  }

  @Transactional(readOnly=true)
  public UserProfile get(UUID userId){return profiles.findById(userId).orElseThrow();}
}
