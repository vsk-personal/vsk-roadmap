package com.vsk.roadmap.service;

import com.vsk.roadmap.domain.*;
import com.vsk.roadmap.dto.*;
import com.vsk.roadmap.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RoadmapService {
  private final RoadmapTrackRepository tracks;
  private final RoadmapModuleRepository modules;
  private final RoadmapTopicRepository topics;
  private final UserTopicProgressRepository progress;
  private final UserTopicNoteRepository notes;
  private final CurrentUserService users;

  public RoadmapService(RoadmapTrackRepository tracks,RoadmapModuleRepository modules,
      RoadmapTopicRepository topics,UserTopicProgressRepository progress,
      UserTopicNoteRepository notes,CurrentUserService users){
    this.tracks=tracks;this.modules=modules;this.topics=topics;this.progress=progress;this.notes=notes;this.users=users;
  }

  @Transactional(readOnly=true)
  public List<TrackDto> listTracks(UUID userId){
    Map<UUID,String> statuses=statusMap(userId);
    List<RoadmapTrack> allTracks=tracks.findAllByOrderByDisplayOrderAsc();
    List<RoadmapModule> allModules=modules.findAllWithTrack();
    List<RoadmapTopic> allTopics=topics.findAllWithModuleAndTrack();
    Map<UUID,List<RoadmapModule>> modulesByTrack=allModules.stream()
      .collect(Collectors.groupingBy(m->m.getTrack().getId()));
    Map<UUID,List<RoadmapTopic>> topicsByModule=allTopics.stream()
      .collect(Collectors.groupingBy(t->t.getModule().getId()));
    return allTracks.stream()
      .map(t->buildTrack(t,modulesByTrack.getOrDefault(t.getId(),List.of()),topicsByModule,statuses))
      .toList();
  }

  @Transactional(readOnly=true)
  public TrackDto getTrack(String slug,UUID userId){
    RoadmapTrack track=tracks.findBySlug(slug).orElseThrow(()->new NoSuchElementException("Roadmap track not found."));
    return buildTrack(track,userId,statusMap(userId),true);
  }

  @Transactional(readOnly=true)
  public ModuleDto getModule(UUID id,UUID userId){
    RoadmapModule module=modules.findById(id).orElseThrow(()->new NoSuchElementException("Module not found."));
    return buildModule(module,statusMap(userId),true);
  }

  @Transactional(readOnly=true)
  public List<TopicDto> getModuleTopics(UUID moduleId,UUID userId){
    if(!modules.existsById(moduleId)) throw new NoSuchElementException("Module not found.");
    Map<UUID,String> statuses=statusMap(userId);
    return topics.findByModule_IdOrderByDisplayOrderAsc(moduleId).stream().map(t->topicDto(t,statuses)).toList();
  }

  @Transactional
  public TopicDto getTopic(UUID topicId,UUID userId){ return getTopic(topicId,userId,true); }

  public TopicDto getTopic(UUID topicId,UUID userId,boolean recordAccess){
    RoadmapTopic topic=topics.findById(topicId).orElseThrow(()->new NoSuchElementException("Topic not found."));
    if(recordAccess) users.recordLastAccessed(userId,topic);
    return topicDto(topic,statusMap(userId));
  }

  @Transactional(readOnly=true)
  public List<TopicDto> listTopics(UUID userId){
    Map<UUID,String> statuses=statusMap(userId);
    return topics.findAll().stream()
      .sorted(Comparator.comparing((RoadmapTopic t)->t.getModule().getTrack().getDisplayOrder())
        .thenComparing(t->t.getModule().getDisplayOrder()).thenComparing(RoadmapTopic::getDisplayOrder))
      .map(t->topicDto(t,statuses)).toList();
  }

  @Transactional(readOnly=true)
  public List<TopicDto> search(String keyword,String status,UUID userId){
    String q=keyword==null?"":keyword.trim().toLowerCase(Locale.ROOT);
    Map<UUID,String> statuses=statusMap(userId);
    return topics.findAll().stream()
      .filter(t->q.isBlank() || (t.getTitle()+" "+t.getDescription()+" "+t.getModule().getName()).toLowerCase(Locale.ROOT).contains(q))
      .filter(t->status==null || status.equalsIgnoreCase("ALL") || status.equalsIgnoreCase(statuses.getOrDefault(t.getId(),"NOT_STARTED")))
      .sorted(Comparator.comparing((RoadmapTopic t)->t.getModule().getTrack().getDisplayOrder())
        .thenComparing(t->t.getModule().getDisplayOrder()).thenComparing(RoadmapTopic::getDisplayOrder))
      .limit(150).map(t->topicDto(t,statuses)).toList();
  }


  @Transactional(readOnly=true)
  public List<TopicAnalysisDto> analysisTopics(UUID userId){
    Map<UUID,UserTopicProgress> progressByTopic=progress.findByUser_Id(userId).stream()
      .collect(Collectors.toMap(p->p.getTopic().getId(),Function.identity(),(a,b)->b));
    return topics.findAllWithModuleAndTrack().stream()
      .sorted(Comparator.comparing((RoadmapTopic t)->t.getModule().getTrack().getDisplayOrder())
        .thenComparing(t->t.getModule().getDisplayOrder()).thenComparing(RoadmapTopic::getDisplayOrder))
      .map(t->{
        UserTopicProgress p=progressByTopic.get(t.getId());
        return new TopicAnalysisDto(t.getId(),t.getTitle(),t.getModule().getTrack().getName(),
          t.getModule().getTrack().getSlug(),t.getModule().getName(),t.getPriority(),t.getDifficulty(),
          t.isOptional(),p==null?"NOT_STARTED":p.getStatus(),
          p==null?null:p.getStartedAt(),p==null?null:p.getCompletedAt(),p==null?null:p.getUpdatedAt());
      }).toList();
  }

  @Transactional(readOnly=true)
  public ProgressSummaryDto summary(UUID userId){
    Map<UUID,String> statuses=statusMap(userId);
    List<RoadmapTrack> allTracks=tracks.findAllByOrderByDisplayOrderAsc();
    List<RoadmapModule> allModules=modules.findAllWithTrack();
    List<RoadmapTopic> allTopics=topics.findAllWithModuleAndTrack();
    Map<UUID,List<RoadmapModule>> modulesByTrack=allModules.stream()
      .collect(Collectors.groupingBy(m->m.getTrack().getId()));
    Map<UUID,List<RoadmapTopic>> topicsByModule=allTopics.stream()
      .collect(Collectors.groupingBy(t->t.getModule().getId()));
    List<TrackDto> trackDtos=allTracks.stream()
      .map(t->buildTrack(t,modulesByTrack.getOrDefault(t.getId(),List.of()),topicsByModule,statuses))
      .toList();
    int completed=(int)statuses.values().stream().filter("COMPLETED"::equals).count();
    int inProgress=(int)statuses.values().stream().filter("IN_PROGRESS"::equals).count();
    int notStarted=Math.max(0,allTopics.size()-completed-inProgress);
    int percent=percentage(completed,allTopics.size());
    List<RoadmapTopic> coreTopics=allTopics.stream().filter(t->"CORE".equals(t.getPriority())&&!t.isOptional()).toList();
    int completedCore=(int)coreTopics.stream().filter(t->"COMPLETED".equals(statuses.getOrDefault(t.getId(),"NOT_STARTED"))).count();
    List<RecentActivityDto> activity=progress.findByUser_IdOrderByUpdatedAtDesc(userId,PageRequest.of(0,8)).stream()
      .map(p->new RecentActivityDto(p.getTopic().getTitle(),p.getStatus(),p.getUpdatedAt(),
        p.getTopic().getModule().getTrack().getName(),p.getTopic().getModule().getName())).toList();
    ContinueLearningDto continueDto=null;
    UserProfile profile=users.get(userId);
    if(profile.getLastAccessedTopic()!=null){
      RoadmapTopic last=profile.getLastAccessedTopic();
      continueDto=new ContinueLearningDto(last.getId(),last.getTitle(),last.getModule().getName(),last.getModule().getTrack().getName());
    }
    return new ProgressSummaryDto(allTracks.size(),allModules.size(),allTopics.size(),completed,
      inProgress,notStarted,percent,coreTopics.size(),completedCore,percentage(completedCore,coreTopics.size()),
      trackDtos,activity,continueDto);
  }

  @Transactional(readOnly=true)
  public ProgressSummaryDto trackProgress(UUID trackId,UUID userId){
    RoadmapTrack track=tracks.findById(trackId).orElseThrow(()->new NoSuchElementException("Track not found."));
    Map<UUID,String> statuses=statusMap(userId);
    TrackDto dto=buildTrack(track,userId,statuses,true);
    int completedCore=dto.coreCompletedTopics();
    return new ProgressSummaryDto(1,dto.moduleCount(),dto.topicCount(),dto.completedTopics(),
      (int)statuses.entrySet().stream().filter(e->"IN_PROGRESS".equals(e.getValue())).count(),
      dto.remainingTopics(),dto.progressPercent(),dto.coreTopicCount(),completedCore,dto.coreProgressPercent(),
      List.of(dto),List.of(),null);
  }

  private TrackDto buildTrack(RoadmapTrack track,UUID userId,Map<UUID,String> statuses,boolean includeModules){
    List<RoadmapModule> moduleList=modules.findByTrack_IdOrderByDisplayOrderAsc(track.getId());
    List<ModuleDto> moduleDtos=moduleList.stream().map(m->buildModule(m,statuses,includeModules)).toList();
    int topicCount=moduleDtos.stream().mapToInt(ModuleDto::topicCount).sum();
    int completed=moduleDtos.stream().mapToInt(ModuleDto::completedTopics).sum();
    int coreCount=moduleDtos.stream().mapToInt(ModuleDto::coreTopicCount).sum();
    int coreCompleted=moduleDtos.stream().mapToInt(ModuleDto::coreCompletedTopics).sum();
    return new TrackDto(track.getId(),track.getName(),track.getSlug(),track.getDescription(),
      track.getDisplayOrder(),moduleDtos.size(),topicCount,completed,topicCount-completed,
      percentage(completed,topicCount),coreCount,coreCompleted,percentage(coreCompleted,coreCount),
      includeModules?moduleDtos:List.of());
  }

  private TrackDto buildTrack(RoadmapTrack track,List<RoadmapModule> moduleList,
      Map<UUID,List<RoadmapTopic>> topicsByModule,Map<UUID,String> statuses){
    List<ModuleDto> moduleDtos=moduleList.stream()
      .map(m->buildModule(m,topicsByModule.getOrDefault(m.getId(),List.of()),statuses,false)).toList();
    int topicCount=moduleDtos.stream().mapToInt(ModuleDto::topicCount).sum();
    int completed=moduleDtos.stream().mapToInt(ModuleDto::completedTopics).sum();
    int coreCount=moduleDtos.stream().mapToInt(ModuleDto::coreTopicCount).sum();
    int coreCompleted=moduleDtos.stream().mapToInt(ModuleDto::coreCompletedTopics).sum();
    return new TrackDto(track.getId(),track.getName(),track.getSlug(),track.getDescription(),
      track.getDisplayOrder(),moduleDtos.size(),topicCount,completed,topicCount-completed,
      percentage(completed,topicCount),coreCount,coreCompleted,percentage(coreCompleted,coreCount),List.of());
  }

  private ModuleDto buildModule(RoadmapModule module,Map<UUID,String> statuses,boolean includeTopics){
    return buildModule(module,topics.findByModule_IdOrderByDisplayOrderAsc(module.getId()),statuses,includeTopics);
  }

  private ModuleDto buildModule(RoadmapModule module,List<RoadmapTopic> topicList,
      Map<UUID,String> statuses,boolean includeTopics){
    int completed=0,coreCount=0,coreCompleted=0;
    List<TopicDto> topicDtos=new ArrayList<>();
    for(RoadmapTopic topic:topicList){
      String status=statuses.getOrDefault(topic.getId(),"NOT_STARTED");
      if("COMPLETED".equals(status)) completed++;
      if("CORE".equals(topic.getPriority())&&!topic.isOptional()){coreCount++;if("COMPLETED".equals(status))coreCompleted++;}
      if(includeTopics) topicDtos.add(topicDto(topic,statuses));
    }
    int requiredCount=(int)topicList.stream().filter(t->!t.isOptional()).count();
    int requiredCompleted=(int)topicList.stream()
      .filter(t->!t.isOptional() && "COMPLETED".equals(statuses.getOrDefault(t.getId(),"NOT_STARTED"))).count();
    String moduleStatus=requiredCount==0?"NOT_STARTED":
      requiredCompleted==requiredCount?"COMPLETED":requiredCompleted>0?"IN_PROGRESS":"NOT_STARTED";
    return new ModuleDto(module.getId(),module.getName(),module.getSlug(),module.getDescription(),
      module.getDisplayOrder(),module.getSource(),module.getExpectedTopicCount(),topicList.size(),completed,
      requiredCount,requiredCompleted,coreCount,coreCompleted,percentage(completed,topicList.size()),
      moduleStatus,includeTopics?topicDtos:List.of());
  }

  private TopicDto topicDto(RoadmapTopic topic,Map<UUID,String> statuses){
    return topicDto(topic,statuses.getOrDefault(topic.getId(),"NOT_STARTED"));
  }
  private TopicDto topicDto(RoadmapTopic t,String status){
    return new TopicDto(t.getId(),t.getTitle(),t.getSlug(),t.getDescription(),t.getLearningObjective(),
      t.getPracticeTask(),t.getPriority(),t.getDifficulty(),t.isOptional(),t.isLegacy(),
      t.getDisplayOrder(),t.getResourceUrl(),t.getSource(),status);
  }
  private Map<UUID,String> statusMap(UUID userId){
    return progress.findByUser_Id(userId).stream().collect(Collectors.toMap(
      p->p.getTopic().getId(),UserTopicProgress::getStatus,(a,b)->b));
  }
  private int percentage(int completed,int total){return total==0?0:(int)Math.round(100.0*completed/total);}
}
