CREATE EXTENSION IF NOT EXISTS pgcrypto;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'anon') THEN CREATE ROLE anon NOLOGIN; END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'authenticated') THEN CREATE ROLE authenticated NOLOGIN; END IF;
END $$;

CREATE TABLE IF NOT EXISTS roadmap_tracks (
  id UUID PRIMARY KEY,
  name TEXT NOT NULL,
  slug TEXT NOT NULL UNIQUE,
  description TEXT NOT NULL,
  display_order INTEGER NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS roadmap_modules (
  id UUID PRIMARY KEY,
  track_id UUID NOT NULL REFERENCES roadmap_tracks(id) ON DELETE CASCADE,
  name TEXT NOT NULL,
  slug TEXT NOT NULL,
  description TEXT NOT NULL,
  display_order INTEGER NOT NULL,
  source TEXT NOT NULL DEFAULT 'VSK Roadmap',
  expected_topic_count INTEGER NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(track_id, slug)
);

CREATE TABLE IF NOT EXISTS roadmap_topics (
  id UUID PRIMARY KEY,
  module_id UUID NOT NULL REFERENCES roadmap_modules(id) ON DELETE CASCADE,
  title TEXT NOT NULL,
  slug TEXT NOT NULL,
  description TEXT NOT NULL,
  learning_objective TEXT NOT NULL,
  practice_task TEXT NOT NULL,
  priority TEXT NOT NULL CHECK (priority IN ('CORE','IMPORTANT','AWARENESS')),
  difficulty TEXT NOT NULL CHECK (difficulty IN ('BEGINNER','INTERMEDIATE','ADVANCED')),
  is_optional BOOLEAN NOT NULL DEFAULT false,
  is_legacy BOOLEAN NOT NULL DEFAULT false,
  display_order INTEGER NOT NULL,
  resource_url TEXT,
  source TEXT NOT NULL DEFAULT 'VSK Roadmap',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(module_id, slug)
);

CREATE TABLE IF NOT EXISTS user_profiles (
  id UUID PRIMARY KEY,
  display_name TEXT,
  email TEXT NOT NULL,
  last_accessed_topic_id UUID REFERENCES roadmap_topics(id) ON DELETE SET NULL,
  last_accessed_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS user_topic_progress (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES user_profiles(id) ON DELETE CASCADE,
  topic_id UUID NOT NULL REFERENCES roadmap_topics(id) ON DELETE CASCADE,
  status TEXT NOT NULL CHECK (status IN ('NOT_STARTED','IN_PROGRESS','COMPLETED')),
  started_at TIMESTAMPTZ,
  completed_at TIMESTAMPTZ,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, topic_id),
  CHECK ((status <> 'COMPLETED') OR completed_at IS NOT NULL)
);

CREATE TABLE IF NOT EXISTS user_topic_notes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES user_profiles(id) ON DELETE CASCADE,
  topic_id UUID NOT NULL REFERENCES roadmap_topics(id) ON DELETE CASCADE,
  content TEXT NOT NULL DEFAULT '',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, topic_id)
);

CREATE INDEX IF NOT EXISTS idx_modules_track_order ON roadmap_modules(track_id, display_order);
CREATE INDEX IF NOT EXISTS idx_topics_module_order ON roadmap_topics(module_id, display_order);
CREATE INDEX IF NOT EXISTS idx_topics_priority ON roadmap_topics(priority);
CREATE INDEX IF NOT EXISTS idx_progress_user_status ON user_topic_progress(user_id, status);
CREATE INDEX IF NOT EXISTS idx_progress_topic ON user_topic_progress(topic_id);
CREATE INDEX IF NOT EXISTS idx_notes_user_updated ON user_topic_notes(user_id, updated_at DESC);

ALTER TABLE roadmap_tracks ENABLE ROW LEVEL SECURITY;
ALTER TABLE roadmap_modules ENABLE ROW LEVEL SECURITY;
ALTER TABLE roadmap_topics ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_topic_progress ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_topic_notes ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON roadmap_tracks, roadmap_modules, roadmap_topics,
  user_profiles, user_topic_progress, user_topic_notes FROM anon, authenticated;
