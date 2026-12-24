import { useState, type ElementType, type FormEvent, type ReactNode } from "react";
import { Link, NavLink, Navigate, Outlet, Route, Routes, useNavigate, useParams } from "react-router-dom";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  Activity, ArrowDownRight, ArrowRight, BookOpen, Bookmark, CheckCircle2,
  ChevronDown, ChevronRight, Cloud, Code2, FileText, Filter,
  LayoutDashboard, LogOut, Menu, Moon, Search, Settings, Sparkles,
  Sun, Target, TrendingUp, X, Eye, EyeOff, BrainCircuit, Network, CircleDot, Loader2, ShieldCheck
} from "lucide-react";
import { api } from "./api";
import { Button } from "./components/ui/button";
import { supabase, useAuth } from "./auth";
import type { Module, Note, Summary, Topic, TopicStatus, Track } from "./types";

function SignIn() {
  const [name,setName] = useState("");
  const [password,setPassword] = useState("");
  const [showPassword,setShowPassword] = useState(false);
  const [message,setMessage] = useState("");
  const [busy,setBusy] = useState(false);
  const navigate=useNavigate();
  const submit=async(e:FormEvent)=>{
    e.preventDefault(); setBusy(true); setMessage("");
    if(!supabase){setMessage("Supabase is not connected yet. Please configure the public project settings.");setBusy(false);return;}
    const accountName=name.trim().toUpperCase();
    if(accountName!=="VSK" && accountName!=="VVNS"){setMessage("Enter VSK or VVNS as the account name.");setBusy(false);return;}
    try {
      const {data,error}=await supabase.functions.invoke("username-login",{body:{name:accountName,password}});
      if(error || !data?.session){setMessage(data?.error || "Invalid account name or password.");return;}
      const result=await supabase.auth.setSession(data.session);
      if(result.error){setMessage("Sign-in could not be completed. Please try again.");return;}
      navigate("/");
    } catch {
      setMessage("We could not complete sign-in. Check your connection and try again.");
    } finally { setBusy(false); }
  };
  return <main className="auth-screen">
    <section className="auth-visual">
      <div className="auth-brand"><div className="brand-mark"><Code2 size={21}/></div><span>VSK ROADMAP</span></div>
      <div className="auth-visual-copy"><span className="hero-badge"><span className="online-dot"/> PERSONAL LEARNING SYSTEM</span><h2>Turn your goals<br/>into a clear path.</h2><p>Structured learning. Measurable progress. A shared view for the people who support your journey.</p></div>
      <div className="auth-role-cards"><div><img className="account-avatar" src="/profiles/vsk.jpg" alt="VSK profile" /><div><strong>VSK</strong><small>LEARNER · FULL ACCESS</small></div><span className="role-access">FULL ACCESS</span></div><div><img className="account-avatar" src="/profiles/vvns.jpg" alt="VVNS profile" /><div><strong>VVNS</strong><small>FATHER · READ ONLY</small></div><span className="role-access">READ ONLY</span></div></div>
      <div className="auth-visual-foot"><span>JAVA FULL STACK</span><span>AI ENGINEERING</span><span>SYSTEM DESIGN</span></div>
    </section>
    <section className="auth-side"><div className="auth-card">
      <div className="login-brand"><div className="brand-mark"><Code2 size={20}/></div><span>VSK RoadMap</span></div>
      <div className="eyebrow">SECURE WORKSPACE ACCESS</div>
      <h1>Welcome back.</h1>
      <p className="muted">Enter your account name and password to continue.</p>
      {!supabase && <div className="notice warning">Supabase is not connected yet. Sign-in will be enabled after project configuration.</div>}
      <form onSubmit={submit} className="stack-form">
        <label>NAME<input type="text" autoComplete="username" required value={name} onChange={e=>setName(e.target.value.toUpperCase())} placeholder="VSK or VVNS" /></label>
        <label>PASSWORD<div className="password-field" style={{position:"relative"}}><input type={showPassword?"text":"password"} autoComplete="current-password" required value={password} onChange={e=>setPassword(e.target.value)} placeholder="Enter your password" style={{paddingRight: "3rem"}}/><button type="button" className="icon-button password-visibility" onClick={()=>setShowPassword(v=>!v)} aria-label={showPassword?"Hide password":"Show password"} aria-pressed={showPassword} title={showPassword?"Hide password":"Show password"} style={{position:"absolute",right:"0.65rem",top:"50%",transform:"translateY(-50%)"}}>{showPassword?<EyeOff size={18}/>:<Eye size={18}/>}</button></div></label>
        {message && <p className="form-message">{message}</p>}
        <Button type="submit" className="button primary wide" disabled={busy || !supabase}>{busy?<Loader2 className="spin" size={17}/>:null}Sign in securely<ArrowRight size={17}/></Button>
      </form>
      <div className="auth-security"><ShieldCheck size={15}/> <span>Your password is handled by Supabase Auth and is never stored in the VSK app.</span></div>
    </div><div className="auth-side-foot">VSK ROADMAP <span>·</span> PRIVATE ACCESS</div></section>
  </main>;
}

function AccessRestricted() {
  const {role}=useAuth();
  const signOut=async()=>{await supabase?.auth.signOut();};
  return <main className="restricted-screen"><div className="restricted-card"><div className="brand-mark"><Code2 size={22}/></div><div className="eyebrow">ROLE NOT ASSIGNED</div><h1>Access is not enabled yet.</h1><p>Your account does not have an approved VSK Roadmap role. Ask the workspace owner to verify your invitation.</p><small>Current access: {role||"Pending role"}</small><button className="button primary" onClick={signOut}>Sign out</button></div></main>;
}

function Protected() {
  const {session,loading,configured,role}=useAuth();
  if(loading) return <div className="full-loader"><Loader2 className="spin" size={24}/><span>Loading your workspace…</span></div>;
  if(!configured || !session) return <SignIn/>;
  if(role!=="VSK" && role!=="FATHER") return <AccessRestricted/>;
  return <Outlet/>;
}
function VskOnly() {
  const {role}=useAuth();
  return role==="VSK"?<Outlet/>:<Navigate to="/" replace/>;
}

const navigation = [
  {label:"Overview",path:"/",icon:LayoutDashboard},
  {label:"My Roadmaps",path:"/roadmaps",icon:BookOpen},
  {label:"Spring Boot",path:"/tracks/java-spring-boot",icon:Code2},
  {label:"Cloud & AWS",path:"/tracks/cloud-aws",icon:Cloud},
  {label:"AI Engineering",path:"/tracks/ai-engineering",icon:BrainCircuit},
  {label:"System Design",path:"/tracks/system-design",icon:Network},
  {label:"My Notes",path:"/notes",icon:FileText},
  {label:"Analytics",path:"/analytics",icon:TrendingUp},
  {label:"Settings",path:"/settings",icon:Settings}
];

function Shell() {
  const {role}=useAuth();
  const [mobileOpen,setMobileOpen]=useState(false);
  const [dark,setDark]=useState(()=>localStorage.getItem("vsk-theme")!=="light");
  const [search,setSearch]=useState("");
  const [accountOpen,setAccountOpen]=useState(false);
  const [sidebarAccountOpen,setSidebarAccountOpen]=useState(false);
  const navigate=useNavigate();
  const accountName=role==="FATHER"?"VVNS":"VSK";
  const accountRole=role==="FATHER"?"Father · Read only":"Learner · Full access";
  const accountPhoto=role==="FATHER"?"/profiles/vvns.jpg":"/profiles/vsk.jpg";
  const toggleTheme=()=>{const n=!dark;setDark(n);localStorage.setItem("vsk-theme",n?"dark":"light");};
  const signOut=async()=>{await supabase?.auth.signOut();};
  return <div className={`app-frame ${dark?"dark":"light"}`}>
    <aside className={`sidebar ${mobileOpen?"open":""}`}>
      <div className="brand"><div className="brand-mark"><Code2 size={20}/></div><div><strong>VSK Roadmap</strong><span>PERSONAL LEARNING OS</span></div><button className="icon-button close-mobile" onClick={()=>setMobileOpen(false)}><X size={18}/></button></div>
      <div className="workspace-pill"><span className="online-dot"/><span>MY WORKSPACE</span><span className="workspace-tag">2026</span></div>
      <div className="nav-label">LEARN</div>
      <nav>{navigation.filter(item=>role==="VSK"||!["/notes","/settings"].includes(item.path)).map(item=><NavLink key={item.path} to={item.path} end={item.path==="/"} onClick={()=>setMobileOpen(false)} className={({isActive})=>`nav-link ${isActive?"active":""}`}><item.icon size={17}/><span>{item.label}</span>{item.path==="/"?<span className="nav-indicator"/>:null}</NavLink>)}</nav>
      <div className="sidebar-bottom">
        <div className="focus-card"><Sparkles size={16}/><strong>Stay consistent.</strong><p>Small sessions compound into real engineering skill.</p><span>ONE TOPIC AT A TIME</span></div>
        <button className="profile-row sidebar-account" type="button" onClick={()=>setSidebarAccountOpen(v=>!v)} aria-expanded={sidebarAccountOpen} aria-haspopup="menu"><span className="profile-meta"><strong>{accountName}</strong><span>{role==="FATHER"?"Father · Read only":"Sai Krishna · Learner"}</span></span><img className="profile-avatar" src={accountPhoto} alt={`${accountName} profile`}/><ChevronDown size={15}/></button>
        {sidebarAccountOpen&&<div className="sidebar-account-menu" role="menu"><div className="sidebar-account-menu-label">SIGNED IN AS {accountName}</div><button type="button" role="menuitem" onClick={signOut}><LogOut size={15}/>Sign out</button></div>}
      </div>
    </aside>
    {mobileOpen && <button className="scrim" onClick={()=>setMobileOpen(false)} aria-label="Close navigation"/>}
    <div className="main-area">
      <header className="topbar"><button className="icon-button mobile-menu" onClick={()=>setMobileOpen(true)}><Menu size={20}/></button><div className="breadcrumb"><span>Workspace</span><ChevronRight size={14}/><strong>Learning dashboard</strong></div><div className="top-actions">
        <label className="global-search"><Search size={16}/><input value={search} onChange={e=>setSearch(e.target.value)} onKeyDown={e=>{if(e.key==="Enter"&&search.trim())navigate(`/search?q=${encodeURIComponent(search)}`);}} placeholder="Search your roadmap"/><kbd>↵</kbd></label>
        <button className="icon-button theme-button" onClick={toggleTheme} title="Toggle theme" aria-label="Toggle theme">{dark?<Sun size={17}/>:<Moon size={17}/>}</button>
        <div className="account-area"><button className={`account-trigger ${accountOpen?"is-open":""}`} onClick={()=>setAccountOpen(v=>!v)} aria-expanded={accountOpen} aria-haspopup="menu"><img src={accountPhoto} alt="" className="account-trigger-avatar"/><span className="account-trigger-copy"><strong>{accountName}</strong><small>{role==="FATHER"?"Father · Read only":"Sai Krishna · Learner"}</small></span><img src={accountPhoto} alt="" className="account-trigger-avatar"/><ChevronDown size={15}/></button>{accountOpen&&<><button className="account-dismiss" aria-label="Close account menu" onClick={()=>setAccountOpen(false)}/><div className="account-menu" role="menu"><div className="account-menu-head"><img src={accountPhoto} alt="" className="account-menu-avatar"/><div><strong>{accountName}</strong><span>{accountRole}</span></div></div><div className="account-menu-divider"/><button className="account-menu-action" role="menuitem" onClick={async()=>{setAccountOpen(false);await signOut();}}><LogOut size={16}/>Sign out</button></div></>}</div>
      </div></header>
      <main className="page-content"><Outlet/></main>
      <footer className="footer"><span>VSK CAREER ROADMAP</span><span>Built for steady progress, not noisy productivity.</span><span>v1.0.0</span></footer>
    </div>
  </div>;
}

function PageHeading({eyebrow,title,desc,action}:{eyebrow:string;title:string;desc:string;action?:ReactNode}) {
  return <div className="page-heading"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1><p>{desc}</p></div>{action}</div>;
}
function ProgressBar({value}:{value:number}) { return <div className="progress-track"><div className="progress-fill" style={{width:`${Math.max(0,Math.min(100,value))}%`}}/></div>; }
function StatCard({label,value,sub,icon:Icon,accent}:{label:string;value:string|number;sub:string;icon:ElementType;accent?:string}) {
  return <div className="stat-card"><div className="stat-top"><span>{label}</span><span className={`stat-icon ${accent||""}`}><Icon size={17}/></span></div><strong className="stat-value">{value}</strong><span className="stat-sub">{sub}</span></div>;
}
function LoadingState({label="Loading roadmap data…"}:{label?:string}) { return <div className="loading-state"><Loader2 className="spin" size={20}/>{label}</div>; }
function ErrorState({error}:{error:unknown}) { return <div className="notice error">{error instanceof Error?error.message:"Something went wrong while loading data."}</div>; }

function Dashboard() {
  const {role}=useAuth();
  const q=useQuery({queryKey:["summary"],queryFn:()=>api<Summary>("/progress/summary")});
  if(q.isLoading)return <LoadingState/>;
  if(q.isError)return <ErrorState error={q.error}/>;
  const s=q.data!;
  const tracks=s.tracks||[];
  return <div className="page-stack">
    <PageHeading eyebrow={role==="FATHER"?"FAMILY PROGRESS VIEW":"YOUR LEARNING SPACE"} title={role==="FATHER"?"VSK’s learning journey.":"Build your next chapter."} desc={role==="FATHER"?"A read-only view of VSK’s learning tracks, completed topics and current focus.":"A clear view of what you’ve learned, what’s next, and where to focus."} action={<Link to="/roadmaps" className="button primary">Explore roadmaps<ArrowRight size={16}/></Link>}/>
    <section className="hero-panel"><div className="hero-copy"><span className="hero-badge"><span className="online-dot"/> YOUR ENGINEERING JOURNEY</span><h2>Progress is built<br/>one concept at a time.</h2><p>Stay focused on the foundations. The depth comes from building, revisiting and applying what you learn.</p><Link to={s.continueLearning?`/topics/${s.continueLearning.topicId}`:"/roadmaps"} className="button hero-button">Continue learning<ArrowRight size={16}/></Link></div><div className="hero-progress"><div className="hero-ring" style={{background:`conic-gradient(var(--mint) ${s.completionPercent||0}%,rgba(255,255,255,.13) 0)`}}><div><strong>{s.completionPercent||0}%</strong><span>COMPLETE</span></div></div><div className="hero-ring-meta"><span>OVERALL COMPLETION</span><strong>{s.completedTopics} <small>of {s.totalTopics} topics</small></strong><small className="core-subline">{s.completedCoreTopics}/{s.totalCoreTopics} CORE TOPICS COMPLETE · {s.coreCompletionPercent}%</small></div></div></section>
    <section className="stats-grid">
      <StatCard label="Learning tracks" value={s.totalTracks} sub="Your core focus areas" icon={Target}/>
      <StatCard label="Total modules" value={s.totalModules} sub="Structured learning units" icon={BookOpen} accent="blue"/>
      <StatCard label="Completed topics" value={s.completedTopics} sub="Saved to your account" icon={CheckCircle2} accent="green"/>
      <StatCard label="In progress" value={s.inProgressTopics} sub={`${s.notStartedTopics} not started`} icon={Activity} accent="orange"/>
    </section>
    <section className="section-block"><div className="section-header"><div><div className="eyebrow">YOUR LEARNING PATHS</div><h2>Track-wise progress</h2></div><Link to="/roadmaps" className="subtle-link">View all tracks<ArrowRight size={15}/></Link></div>
      <div className="track-grid">{tracks.map((t,i)=><TrackCard track={t} key={t.id} index={i}/>)}</div>
    </section>
    <section className="lower-grid">
      <div className="surface-panel"><div className="panel-heading"><div><div className="eyebrow">PICK UP WHERE YOU LEFT OFF</div><h3>Continue learning</h3></div><Bookmark size={18}/></div>
        {s.continueLearning?<Link className="continue-row" to={`/topics/${s.continueLearning.topicId}`}><div className="continue-icon"><BookOpen size={19}/></div><div><strong>{s.continueLearning.topicTitle}</strong><span>{s.continueLearning.trackName} / {s.continueLearning.moduleName}</span></div><ArrowRight size={17}/></Link>:<div className="empty-state">Your next topic will appear here after you start learning.</div>}
      </div>
      <div className="surface-panel"><div className="panel-heading"><div><div className="eyebrow">LATEST CHANGES</div><h3>Recent activity</h3></div><Activity size={18}/></div>
        {s.recentActivity?.length?s.recentActivity.slice(0,5).map((a,i)=><div className="activity-row" key={`${a.topicTitle}-${a.updatedAt}-${i}`}><span className={`activity-dot ${a.status==="COMPLETED"?"done":""}`}/><div><strong>{a.topicTitle}</strong><span>{a.moduleName} · {a.trackName}</span></div><time>{new Date(a.updatedAt).toLocaleDateString()}</time></div>):<div className="empty-state">No progress changes yet. Complete a topic to see activity here.</div>}
      </div>
    </section>
  </div>;
}

function TrackCard({track,index=0}:{track:Track & {remainingTopics?:number};index?:number}) {
  const icons=[Code2,Cloud,BrainCircuit,Network]; const Icon=icons[index%icons.length];
  return <Link to={`/tracks/${track.slug}`} className="track-card"><div className="track-card-top"><div className={`track-symbol symbol-${index%4}`}><Icon size={19}/></div><span className="track-arrow"><ArrowDownRight size={16}/></span></div><h3>{track.name}</h3><p>{track.description}</p><div className="track-numbers"><strong>{track.completedTopics||0}<span> / {track.topicCount||0} topics</span></strong><b>{track.progressPercent||0}%</b></div><ProgressBar value={track.progressPercent||0}/><div className="track-card-bottom"><span>{track.moduleCount} modules · {track.coreCompletedTopics||0}/{track.coreTopicCount||0} core</span><span>Continue <ArrowRight size={14}/></span></div></Link>;
}

function Roadmaps() {
  const q=useQuery({queryKey:["tracks"],queryFn:()=>api<Track[]>("/roadmaps")});
  const [query,setQuery]=useState(new URLSearchParams(location.search).get("q")||"");
  if(q.isLoading)return <LoadingState/>;
  if(q.isError)return <ErrorState error={q.error}/>;
  const filtered=(q.data||[]).filter(t=>`${t.name} ${t.description}`.toLowerCase().includes(query.toLowerCase()));
  return <div className="page-stack"><PageHeading eyebrow="LEARNING LIBRARY" title="My roadmaps" desc="Four connected paths designed around practical software engineering skills."/>
    <div className="filter-bar"><Search size={17}/><input placeholder="Filter tracks…" value={query} onChange={e=>setQuery(e.target.value)}/><span>{filtered.length} tracks</span></div>
    <div className="track-grid roadmap-grid">{filtered.map((t,i)=><TrackCard track={t} key={t.id} index={i}/>)}</div>
    <div className="notice">Roadmap titles and ordering follow the supplied brief. Learning notes and practice prompts are supporting material written for this platform.</div>
  </div>;
}

function TrackPage() {
  const {role}=useAuth();
  const canEdit=role==="VSK";
  const {slug=""}=useParams();
  const q=useQuery({queryKey:["track",slug],queryFn:()=>api<Track & {modules:Module[]}>(`/roadmaps/${slug}`)});
  const [statusFilter,setStatusFilter]=useState("ALL");
  const [priorityFilter,setPriorityFilter]=useState("ALL");
  const [difficultyFilter,setDifficultyFilter]=useState("ALL");
  const [search,setSearch]=useState("");
  if(q.isLoading)return <LoadingState/>;
  if(q.isError)return <ErrorState error={q.error}/>;
  const track=q.data!;
  const modules=track.modules||[];
  const matchedModules=modules.map(m=>({...m,topics:m.topics.filter(t=>
    `${t.title} ${t.description} ${m.name}`.toLowerCase().includes(search.toLowerCase()) &&
    (statusFilter==="ALL"||t.status===statusFilter) &&
    (priorityFilter==="ALL"||t.priority===priorityFilter) &&
    (difficultyFilter==="ALL"||t.difficulty===difficultyFilter)
  )})).filter(m=>m.topics.length>0);
  return <div className="page-stack"><div className="back-row"><Link to="/roadmaps">← All roadmaps</Link><span>/ {track.name}</span></div>
    <div className="track-hero"><div><div className="eyebrow">LEARNING TRACK / {track.moduleCount} MODULES</div><h1>{track.name}</h1><p>{track.description}</p><div className="track-hero-stats"><strong>{track.completedTopics} <small>completed</small></strong><strong>{track.topicCount-track.completedTopics} <small>remaining</small></strong><strong>{track.progressPercent}% <small>all topics</small></strong><strong>{track.coreCompletedTopics||0}/{track.coreTopicCount||0} <small>core</small></strong></div></div><div className="track-big-number">{String(track.progressPercent||0).padStart(2,"0")}<span>%</span></div></div>
    <div className="toolbar"><label className="filter-search"><Search size={16}/><input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search topics or modules…"/></label><label className="select-wrap"><Filter size={15}/><select value={statusFilter} onChange={e=>setStatusFilter(e.target.value)}><option value="ALL">All statuses</option><option value="NOT_STARTED">Not started</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option></select></label><label className="select-wrap"><select aria-label="Filter priority" value={priorityFilter} onChange={e=>setPriorityFilter(e.target.value)}><option value="ALL">All priorities</option><option value="CORE">Core</option><option value="IMPORTANT">Important</option><option value="AWARENESS">Awareness</option></select></label><label className="select-wrap"><select aria-label="Filter difficulty" value={difficultyFilter} onChange={e=>setDifficultyFilter(e.target.value)}><option value="ALL">All levels</option><option value="BEGINNER">Beginner</option><option value="INTERMEDIATE">Intermediate</option><option value="ADVANCED">Advanced</option></select></label></div>
    <div className="module-list">{matchedModules.map(m=><ModulePanel key={m.id} module={m} canEdit={canEdit}/>)}</div>
    {matchedModules.length===0&&<div className="empty-state large">No topics match the current search and filter.</div>}
  </div>;
}

function ModulePanel({module,canEdit=true}:{module:Module;canEdit?:boolean}) {
  const [open,setOpen]=useState(false);
  const count=module.completedTopics||0;
  return <section className={`module-card ${open?"expanded":""}`}><button className="module-head" onClick={()=>setOpen(!open)}>
    <span className="module-number">{String(module.displayOrder).padStart(2,"0")}</span><span className="module-main"><strong>{module.name}</strong><small>{module.source} · {module.topicCount} topics · {module.coreCompletedTopics}/{module.coreTopicCount} core complete</small><ProgressBar value={module.progressPercent||0}/></span><span className="module-completion">{count}/{module.topicCount}<small>{module.status==="COMPLETED"?"Complete":`${module.progressPercent||0}% overall`}</small></span>{open?<ChevronDown size={18}/>:<ChevronRight size={18}/>}</button>
    {open&&<div className="topic-list">{module.topics.map(t=><TopicRow key={t.id} topic={t} canEdit={canEdit}/>)}</div>}
  </section>;
}

function TopicRow({topic,canEdit=true}:{topic:Topic;canEdit?:boolean}) {
  const qc=useQueryClient();
  const m=useMutation({mutationFn:(status:TopicStatus)=>api(`/progress/topics/${topic.id}`,{method:"PUT",body:JSON.stringify({status})}),
    onMutate:async()=>{
      await qc.cancelQueries(); const keys=qc.getQueryCache().findAll().map(q=>q.queryKey);
      const snapshots=keys.map(k=>[k,qc.getQueryData(k)] as const);
      // The route's module data is invalidated after mutation. No client-only progress is persisted.
      return {snapshots};
    },
    onError:(_err,_v,ctx)=>ctx?.snapshots.forEach(([k,v])=>qc.setQueryData(k,v)),
    onSettled:()=>{qc.invalidateQueries({queryKey:["track"]});qc.invalidateQueries({queryKey:["summary"]});qc.invalidateQueries({queryKey:["tracks"]});}
  });
  const checked=topic.status==="COMPLETED";
  return <div className="topic-row"><label className={`topic-check ${checked?"checked":""}`}><input aria-label={`Mark ${topic.title} complete`} type="checkbox" checked={checked} disabled={!canEdit||m.isPending} onChange={e=>m.mutate(e.target.checked?"COMPLETED":"NOT_STARTED")}/><span><CheckCircle2 size={15}/></span></label><Link className={`topic-title ${checked?"completed":""}`} to={`/topics/${topic.id}`}>{topic.title}</Link><div className="topic-tags"><span className={`priority-tag ${topic.priority.toLowerCase()}`}>{topic.priority}</span>{topic.legacy&&<span className="legacy-tag">LEGACY</span>}{topic.optional&&<span className="optional-tag">OPTIONAL</span>}</div><span className={`topic-status ${topic.status.toLowerCase()}`}>{topic.status.replace("_"," ")}</span>{canEdit&&m.isPending&&<Loader2 size={14} className="spin"/>}{canEdit&&m.isError&&<span className="inline-error" title={String(m.error)}>Save failed</span>}</div>;
}

function TopicPage() {
  const {role}=useAuth();
  const canEdit=role==="VSK";
  const {topicId=""}=useParams();
  const navigate=useNavigate();
  const qc=useQueryClient();
  const q=useQuery({queryKey:["topic",topicId],queryFn:()=>api<Topic>(`/topics/${topicId}`)});
  const noteQ=useQuery({queryKey:["note",topicId],queryFn:()=>api<Note|null>(`/topics/${topicId}/notes`),enabled:canEdit});
  const [note,setNote]=useState<string|null>(null);
  const progress=useMutation({mutationFn:(status:TopicStatus)=>api(`/progress/topics/${topicId}`,{method:"PUT",body:JSON.stringify({status})}),onSuccess:()=>{qc.invalidateQueries({queryKey:["topic",topicId]});qc.invalidateQueries({queryKey:["track"]});qc.invalidateQueries({queryKey:["summary"]});}});
  const saveNote=useMutation({mutationFn:(content:string)=>api<Note>(`/topics/${topicId}/notes`,{method:"POST",body:JSON.stringify({content})}),onSuccess:(data)=>{setNote(data.content);qc.setQueryData(["note",topicId],data);qc.invalidateQueries({queryKey:["notes"]});}});
  if(q.isLoading)return <LoadingState/>;
  if(q.isError)return <ErrorState error={q.error}/>;
  const t=q.data!;
  const value=note??noteQ.data?.content??"";
  return <div className="page-stack"><div className="back-row"><button className="text-button" onClick={()=>navigate(-1)}>← Back</button><span>/ Topic detail</span></div>
    <div className="topic-detail-head"><div className="eyebrow">{t.priority} / {t.difficulty}</div><h1>{t.title}</h1><p>{t.description}</p><div className="topic-detail-meta">{t.legacy&&<span className="legacy-tag">LEGACY MATERIAL</span>}{t.optional&&<span className="optional-tag">OPTIONAL</span>}{t.source&&<span className="source-tag">{t.source}</span>}</div></div>
    <div className="detail-grid"><div className="detail-main">
      <section className="surface-panel detail-section"><div className="eyebrow">LEARNING OBJECTIVE</div><h3>What you should understand</h3><p>{t.learningObjective}</p></section>
      <section className="surface-panel detail-section"><div className="eyebrow">PRACTICE</div><h3>Put the concept to work</h3><p>{t.practiceTask}</p><span className="authored-label">ROADMAP-AUTHORED EXERCISE</span></section>
      {t.resourceUrl&&<section className="surface-panel detail-section"><div className="eyebrow">REFERENCE</div><h3>Official documentation</h3><a className="external-link" href={t.resourceUrl} target="_blank" rel="noreferrer">{new URL(t.resourceUrl).hostname}<ArrowRight size={14}/></a></section>}
    </div><aside className="surface-panel detail-aside">{canEdit?<><div className="eyebrow">YOUR PROGRESS</div><h3>Topic status</h3><select className="status-select" value={t.status} onChange={e=>progress.mutate(e.target.value as TopicStatus)}><option value="NOT_STARTED">Not started</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option></select>{progress.isPending&&<small>Saving…</small>}{progress.isError&&<p className="inline-error">Could not save status.</p>}<div className="divider"/><div className="eyebrow">PERSONAL NOTES</div><h3>Capture what you learn</h3><textarea className="notes-editor" placeholder="Key ideas, questions, examples…" value={value} onChange={e=>setNote(e.target.value)} rows={9}/><button className="button primary wide" disabled={saveNote.isPending||noteQ.isLoading} onClick={()=>saveNote.mutate(value)}>{saveNote.isPending?"Saving…":"Save notes"}</button>{saveNote.isSuccess&&<small className="success-text">Notes saved.</small>}</>:<><div className="eyebrow">VSK PROGRESS</div><h3>Read-only topic status</h3><div className="readonly-status"><span className={t.status==="COMPLETED"?"status-complete":t.status==="IN_PROGRESS"?"status-progress":"status-idle"}/>{t.status.replaceAll("_"," ")}</div><p className="muted">This family account can review progress but cannot change learning records or personal notes.</p></>}</aside></div>
  </div>;
}

function NotesPage() {
  const q=useQuery({queryKey:["notes"],queryFn:()=>api<Note[]>("/notes")});
  const [filter,setFilter]=useState("");
  if(q.isLoading)return <LoadingState/>;
  if(q.isError)return <ErrorState error={q.error}/>;
  const notes=(q.data||[]).filter(n=>`${n.topicTitle||""} ${n.content}`.toLowerCase().includes(filter.toLowerCase()));
  return <div className="page-stack"><PageHeading eyebrow="YOUR KNOWLEDGE BASE" title="My notes" desc="A searchable collection of the notes you’ve saved against learning topics."/>
    <div className="filter-bar"><Search size={17}/><input value={filter} onChange={e=>setFilter(e.target.value)} placeholder="Search notes and topic titles…"/><span>{notes.length} notes</span></div>
    <div className="notes-grid">{notes.map(n=><Link to={`/topics/${n.topicId}`} key={n.id} className="note-card"><div className="eyebrow">TOPIC NOTE</div><h3>{n.topicTitle||"Learning note"}</h3><p>{n.content}</p><span>Updated {new Date(n.updatedAt).toLocaleDateString()} <ArrowRight size={14}/></span></Link>)}</div>
    {!notes.length&&<div className="empty-state large">No saved notes yet. Open any topic to add your notes.</div>}
  </div>;
}

function Analytics() {
  const q=useQuery({queryKey:["summary"],queryFn:()=>api<Summary>("/progress/summary")});
  if(q.isLoading)return <LoadingState/>;
  if(q.isError)return <ErrorState error={q.error}/>;
  const s=q.data!;
  return <div className="page-stack"><PageHeading eyebrow="MEASURE THE WORK" title="Progress analytics" desc="A data-backed view of completion across your learning tracks."/>
    <div className="analytics-overview"><div><div className="eyebrow">TOTAL COMPLETION</div><strong>{s.completionPercent}%</strong><span>{s.completedTopics} completed of {s.totalTopics} topics</span></div><div className="analytics-donut" style={{background:`conic-gradient(var(--mint) ${s.completionPercent}%,var(--line) 0)`}}><div>{s.completionPercent}%</div></div></div>
    <div className="stats-grid"><StatCard label="Completed" value={s.completedTopics} sub="Topics mastered" icon={CheckCircle2} accent="green"/><StatCard label="In progress" value={s.inProgressTopics} sub="Active topics" icon={Activity} accent="blue"/><StatCard label="Not started" value={s.notStartedTopics} sub="Topics to explore" icon={CircleDot}/><StatCard label="Tracks" value={s.totalTracks} sub="Learning areas" icon={Target}/><StatCard label="Core progress" value={`${s.coreCompletionPercent}%`} sub={`${s.completedCoreTopics} of ${s.totalCoreTopics} core topics`} icon={Target} accent="green"/></div>
    <section className="surface-panel analytics-tracks"><div className="eyebrow">COMPLETION BY TRACK</div><h3>Where you stand</h3>{s.tracks.map(t=><div className="analytics-track-row" key={t.id}><div><strong>{t.name}</strong><span>{t.completedTopics} completed / {t.topicCount} topics</span></div><b>{t.progressPercent}%</b><ProgressBar value={t.progressPercent}/></div>)}</section>
  </div>;
}

function SettingsPage() {
  const {session}=useAuth();
  const [displayName,setDisplayName]=useState(session?.user.user_metadata?.display_name||"");
  const [message,setMessage]=useState("");
  const [busy,setBusy]=useState(false);
  const save=async()=>{
    setBusy(true);setMessage("");
    try{await api("/users/me",{method:"PUT",body:JSON.stringify({displayName})});setMessage("Profile updated.");}
    catch(e){setMessage(e instanceof Error?e.message:"Could not update profile.");}
    finally{setBusy(false);}
  };
  return <div className="page-stack"><PageHeading eyebrow="PREFERENCES" title="Settings" desc="Manage your profile and learning workspace preferences."/>
    <section className="surface-panel settings-card"><div className="eyebrow">PROFILE</div><h3>Your account</h3><label>Display name<input value={displayName} onChange={e=>setDisplayName(e.target.value)} placeholder="Your name"/></label><button className="button primary" onClick={save} disabled={busy}>{busy?"Saving…":"Save profile"}</button>{message&&<p className="form-message">{message}</p>}</section>
    <section className="surface-panel settings-card"><div className="eyebrow">DATA & PRIVACY</div><h3>Progress storage</h3><p className="muted">Learning progress and notes are stored by the Spring Boot API in PostgreSQL. Theme preference is stored locally on this device.</p><p className="muted">Your progress is associated with the verified Supabase user session, not a user ID supplied by the browser.</p></section>
  </div>;
}

function GlobalSearch() {
  const [term,setTerm]=useState(()=>new URLSearchParams(location.search).get("q")||"");
  const [status,setStatus]=useState("ALL");
  const q=useQuery({queryKey:["search",term,status],queryFn:()=>api<Topic[]>(`/topics/search?keyword=${encodeURIComponent(term)}&status=${status}`),enabled:term.trim().length>1});
  return <div className="page-stack"><PageHeading eyebrow="FIND A CONCEPT" title="Search the roadmap" desc="Search across topic titles, explanations and modules."/>
    <div className="toolbar"><label className="filter-search"><Search size={16}/><input autoFocus value={term} onChange={e=>setTerm(e.target.value)} placeholder="Try “JWT”, “RAG” or “database indexing”…"/></label><label className="select-wrap"><Filter size={15}/><select value={status} onChange={e=>setStatus(e.target.value)}><option value="ALL">All statuses</option><option value="NOT_STARTED">Not started</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option></select></label></div>
    {q.isLoading&&term.length>1&&<LoadingState/>}{q.isError&&<ErrorState error={q.error}/>}
    <div className="search-results">{(q.data||[]).map(t=><Link to={`/topics/${t.id}`} key={t.id}><div><strong>{t.title}</strong><span>{t.description}</span></div><span className="priority-tag">{t.priority}</span><ArrowRight size={16}/></Link>)}</div>
    {term.length<=1&&<div className="empty-state large">Enter at least two characters to search.</div>}
    {term.length>1&&q.data?.length===0&&!q.isLoading&&<div className="empty-state large">No topics found for that search.</div>}
  </div>;
}

function RedirectTrack() { return <Navigate to="/roadmaps" replace/>; }

export default function App() {
  return <Routes>
    <Route element={<Protected/>}>
      <Route element={<Shell/>}>
        <Route index element={<Dashboard/>}/>
        <Route path="/roadmaps" element={<Roadmaps/>}/>
        <Route path="/tracks/:slug" element={<TrackPage/>}/>
        <Route path="/topics/:topicId" element={<TopicPage/>}/>
        <Route element={<VskOnly/>}>
          <Route path="/notes" element={<NotesPage/>}/>
          <Route path="/settings" element={<SettingsPage/>}/>
        </Route>
        <Route path="/analytics" element={<Analytics/>}/>
        <Route path="/search" element={<GlobalSearch/>}/>
        <Route path="/spring-boot" element={<Navigate to="/tracks/java-spring-boot" replace/>}/>
        <Route path="/cloud-aws" element={<Navigate to="/tracks/cloud-aws" replace/>}/>
        <Route path="*" element={<RedirectTrack/>}/>
      </Route>
    </Route>
  </Routes>;
}
