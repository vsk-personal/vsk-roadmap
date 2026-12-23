import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { createClient, type Session } from "@supabase/supabase-js";

const supabaseUrl = import.meta.env.VITE_SUPABASE_URL as string | undefined;
const supabaseKey = import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY as string | undefined;
export const supabase = supabaseUrl && supabaseKey ? createClient(supabaseUrl, supabaseKey) : null;

export type VskRole = "VSK" | "FATHER" | null;
type AuthState = { session: Session | null; loading: boolean; configured: boolean; role: VskRole };
const AuthContext = createContext<AuthState>({ session: null, loading: true, configured: !!supabase, role: null });
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(null);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    if (!supabase) { setLoading(false); return; }
    let active = true;
    supabase.auth.getSession().then(({ data, error }) => {
      if (error) console.error("Could not restore Supabase session", error.message);
      if (active) { setSession(data.session); setLoading(false); }
    });
    const { data: listener } = supabase.auth.onAuthStateChange((_event, next) => {
      setSession(next);
      setLoading(false);
    });
    return () => { active = false; listener.subscription.unsubscribe(); };
  }, []);
  const roleValue = session?.user.app_metadata?.vsk_role;
  const role: VskRole = roleValue === "VSK" || roleValue === "FATHER" ? roleValue : null;
  const value = useMemo(() => ({ session, loading, configured: !!supabase, role }), [session, loading, role]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
