export type TopicStatus = "NOT_STARTED" | "IN_PROGRESS" | "COMPLETED";
export type Priority = "CORE" | "IMPORTANT" | "AWARENESS";
export type Difficulty = "BEGINNER" | "INTERMEDIATE" | "ADVANCED";

export interface Topic {
  id: string; title: string; slug: string; description: string;
  learningObjective: string; practiceTask: string; priority: Priority;
  difficulty: Difficulty; optional: boolean; legacy: boolean;
  displayOrder: number; resourceUrl?: string | null; source?: string;
  status: TopicStatus;
}
export interface Module {
  id: string; name: string; slug: string; description: string;
  displayOrder: number; source: string; expectedTopicCount: number;
  topicCount: number; completedTopics: number; coreTopicCount: number;
  coreCompletedTopics: number; progressPercent: number; status: TopicStatus;
  topics: Topic[];
}
export interface Track {
  id: string; name: string; slug: string; description: string;
  displayOrder: number; moduleCount: number; topicCount: number;
  completedTopics: number; progressPercent: number; coreTopicCount?: number;
  coreCompletedTopics?: number; coreProgressPercent?: number; modules?: Module[];
}
export interface Note { id: string; topicId: string; content: string; updatedAt: string; topicTitle?: string; }
export interface Summary {
  totalTracks: number; totalModules: number; totalTopics: number;
  completedTopics: number; inProgressTopics: number; notStartedTopics: number;
  completionPercent: number; totalCoreTopics: number; completedCoreTopics: number;
  coreCompletionPercent: number; tracks: Array<Track & { remainingTopics: number }>;
  recentActivity: Array<{ topicTitle: string; status: TopicStatus; updatedAt: string; trackName: string; moduleName: string }>;
  continueLearning?: { topicId: string; topicTitle: string; moduleName: string; trackName: string };
}

export interface TopicAnalysis {
  id: string;
  title: string;
  trackName: string;
  trackSlug: string;
  moduleName: string;
  priority: Priority;
  difficulty: Difficulty;
  optional: boolean;
  status: TopicStatus;
  startedAt: string | null;
  completedAt: string | null;
  updatedAt: string | null;
}
