-- Invitation-only VSK Roadmap roles. Role claims are written to trusted app_metadata,
-- never user_metadata, and verified by the Spring API on every request.
CREATE SCHEMA IF NOT EXISTS private;
REVOKE ALL ON SCHEMA private FROM PUBLIC, anon, authenticated;

CREATE TABLE IF NOT EXISTS private.role_invites (
  email TEXT PRIMARY KEY CHECK (email = lower(btrim(email))),
  vsk_role TEXT NOT NULL CHECK (vsk_role IN ('VSK','FATHER')),
  linked_email TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (
    (vsk_role = 'VSK' AND linked_email IS NULL)
    OR
    (vsk_role = 'FATHER' AND linked_email IS NOT NULL AND linked_email = lower(btrim(linked_email)))
  )
);
CREATE UNIQUE INDEX IF NOT EXISTS role_invites_single_vsk
  ON private.role_invites(vsk_role) WHERE vsk_role = 'VSK';
ALTER TABLE private.role_invites ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON private.role_invites FROM PUBLIC, anon, authenticated;

CREATE OR REPLACE FUNCTION private.assign_vsk_role_from_invite()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
  invitation private.role_invites%ROWTYPE;
  learner_id UUID;
  account_email TEXT;
BEGIN
  account_email := lower(btrim(coalesce(NEW.email, '')));
  SELECT * INTO invitation
  FROM private.role_invites
  WHERE email = account_email;

  IF NOT FOUND THEN
    RAISE EXCEPTION 'This VSK Roadmap account is invitation-only. Contact the VSK administrator.'
      USING ERRCODE = '42501';
  END IF;

  IF invitation.vsk_role = 'FATHER' THEN
    SELECT u.id INTO learner_id
    FROM auth.users AS u
    WHERE lower(u.email) = invitation.linked_email
      AND u.raw_app_meta_data ->> 'vsk_role' = 'VSK'
      AND u.id <> NEW.id
    LIMIT 1;

    IF learner_id IS NULL THEN
      RAISE EXCEPTION 'The VSK learner account must be registered before the FATHER account.'
        USING ERRCODE = '23514';
    END IF;
  END IF;

  UPDATE auth.users
  SET raw_app_meta_data =
    CASE
      WHEN invitation.vsk_role = 'FATHER' THEN
        coalesce(raw_app_meta_data, '{}'::jsonb)
          || jsonb_build_object('vsk_role', 'FATHER', 'linked_user_id', learner_id::text)
      ELSE
        (coalesce(raw_app_meta_data, '{}'::jsonb) - 'linked_user_id')
          || jsonb_build_object('vsk_role', 'VSK')
    END
  WHERE id = NEW.id;

  INSERT INTO public.user_profiles(id, email, created_at, updated_at)
  VALUES (
    NEW.id,
    coalesce(NEW.email, 'user+' || NEW.id::text || '@supabase.local'),
    now(),
    now()
  )
  ON CONFLICT (id) DO UPDATE
    SET email = EXCLUDED.email, updated_at = now();

  RETURN NEW;
END;
$$;

REVOKE ALL ON FUNCTION private.assign_vsk_role_from_invite() FROM PUBLIC, anon, authenticated;
DROP TRIGGER IF EXISTS on_auth_user_created_assign_vsk_role ON auth.users;
CREATE TRIGGER on_auth_user_created_assign_vsk_role
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION private.assign_vsk_role_from_invite();
