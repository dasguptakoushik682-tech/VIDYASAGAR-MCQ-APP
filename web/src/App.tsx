import { useEffect, useState } from 'react';
import {
  getRedirectResult,
  onAuthStateChanged,
  signInWithPopup,
  signInWithRedirect,
  signOut,
  type User,
} from 'firebase/auth';
import {
  Award,
  BarChart3,
  BookOpen,
  ClipboardList,
  Database,
  FileBarChart,
  GraduationCap,
  LogOut,
  Menu,
  PlusCircle,
  Settings as SettingsIcon,
  ShieldAlert,
  Trophy,
  UserCheck,
  Users,
  X,
} from 'lucide-react';
import { getFirebaseBundle, type FirebaseBundle } from './firebase/config';
import {
  resolveAndBootstrapUserRole,
  subscribePortalCollections,
} from './services/firestoreService';
import type {
  AdminProfile,
  Exam,
  ExamQuestion,
  ExamReport,
  ExamResult,
  InstituteSettings,
  QuestionBankItem,
  RankingEntry,
  StudentProfile,
  Submission,
  TeacherProfile,
  UserProfile,
  UserRole,
  ViolationRecord,
} from './types/models';
import { AuthGate } from './components/AuthGate';
import { AdminPortal, type AdminTab } from './components/AdminPortal';
import { TeacherPortal, type TeacherTab } from './components/TeacherPortal';
import { StudentPortal, type StudentTab } from './components/StudentPortal';
import { ExamTakingView } from './components/ExamTakingView';

type ActivePortalView = 'admin' | 'teacher' | 'student';

const DEFAULT_SETTINGS: InstituteSettings = {
  id: 'institute',
  instituteName: 'Vidyasagar Institute',
  defaultDurationMinutes: 30,
  allowEnglish: true,
  allowBengali: true,
  autoTranslateBilingual: true,
  preferredLanguage: 'en',
  antiCheatStrictMode: true,
  autoLockOnSwitch: true,
  passPercentage: 40,
  updatedAtMillis: Date.now(),
};

export function App() {
  const [fb, setFb] = useState<FirebaseBundle | null>(null);
  const [user, setUser] = useState<User | null>(null);
  const [role, setRole] = useState<UserRole>('student');
  const [portalView, setPortalView] = useState<ActivePortalView>('student');
  const [authLoading, setAuthLoading] = useState(true);
  const [authError, setAuthError] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  // Navigation Tabs per Portal
  const [adminTab, setAdminTab] = useState<AdminTab>('dashboard');
  const [teacherTab, setTeacherTab] = useState<TeacherTab>('exams');
  const [studentTab, setStudentTab] = useState<StudentTab>('exams');

  // Shared Firestore State
  const [settings, setSettings] = useState<InstituteSettings>(DEFAULT_SETTINGS);
  const [myStudentProfile, setMyStudentProfile] = useState<StudentProfile | null>(null);
  const [exams, setExams] = useState<Exam[]>([]);
  const [submissions, setSubmissions] = useState<Submission[]>([]);
  const [results, setResults] = useState<ExamResult[]>([]);
  const [rankings, setRankings] = useState<RankingEntry[]>([]);
  const [violations, setViolations] = useState<ViolationRecord[]>([]);
  const [students, setStudents] = useState<StudentProfile[]>([]);
  const [reports, setReports] = useState<ExamReport[]>([]);
  const [questionBank, setQuestionBank] = useState<QuestionBankItem[]>([]);
  const [users, setUsers] = useState<UserProfile[]>([]);
  const [teachers, setTeachers] = useState<TeacherProfile[]>([]);
  const [, setAdmins] = useState<AdminProfile[]>([]);

  // Active Exam Runner State
  const [activeExamSession, setActiveExamSession] = useState<{
    exam: Exam;
    questions: ExamQuestion[];
    submissionId: string;
  } | null>(null);

  const notify = (msg: string) => {
    setToast(msg);
  };

  useEffect(() => {
    if (!toast) return;
    const t = window.setTimeout(() => setToast(null), 5000);
    return () => window.clearTimeout(t);
  }, [toast]);

  useEffect(() => {
    let mounted = true;
    let unsubAuth: (() => void) | undefined;
    let unsubDb: (() => void) | undefined;

    const formatAuthError = (err: unknown): string => {
      const code =
        err && typeof err === 'object' && 'code' in err ? String((err as { code?: string }).code) : '';
      if (code === 'auth/unauthorized-domain' && typeof window !== 'undefined') {
        return `Domain "${window.location.hostname}" is not authorized for Google Sign-In. Add it in Firebase Console → Authentication → Settings → Authorized domains.`;
      }
      if (code === 'auth/popup-closed-by-user') {
        return 'Sign-in window was closed before completing login. Please try again or use Redirect Sign-In.';
      }
      return err instanceof Error ? err.message : 'Google Sign-In failed.';
    };

    getFirebaseBundle()
      .then(async (bundle) => {
        if (!mounted) return;
        setFb(bundle);

        try {
          await getRedirectResult(bundle.auth);
        } catch (err) {
          if (mounted) setAuthError(formatAuthError(err));
        }
        if (!mounted) return;

        unsubAuth = onAuthStateChanged(bundle.auth, async (nextUser) => {
          unsubDb?.();
          unsubDb = undefined;

          if (!nextUser) {
            setUser(null);
            setRole('student');
            setPortalView('student');
            setMyStudentProfile(null);
            setExams([]);
            setSubmissions([]);
            setResults([]);
            setRankings([]);
            setViolations([]);
            setStudents([]);
            setReports([]);
            setQuestionBank([]);
            setUsers([]);
            setTeachers([]);
            setAdmins([]);
            setActiveExamSession(null);
            setAuthLoading(false);
            return;
          }

          setAuthLoading(true);
          try {
            const resolved = await resolveAndBootstrapUserRole(bundle.db, nextUser);
            if (!mounted) return;
            setUser(nextUser);
            setRole(resolved);
            setPortalView(resolved);

            unsubDb = subscribePortalCollections(bundle.db, nextUser.uid, resolved, {
              onSettings: setSettings,
              onMyStudentProfile: setMyStudentProfile,
              onExams: setExams,
              onSubmissions: setSubmissions,
              onResults: setResults,
              onRankings: setRankings,
              onViolations: setViolations,
              onStudents: setStudents,
              onReports: setReports,
              onQuestionBank: setQuestionBank,
              onUsers: setUsers,
              onTeachers: setTeachers,
              onAdmins: setAdmins,
              onError: (msg) => setToast(msg),
            });
          } catch (err) {
            setAuthError(err instanceof Error ? err.message : 'Failed to initialize session.');
          } finally {
            if (mounted) setAuthLoading(false);
          }
        });
      })
      .catch((err) => {
        setAuthError(err instanceof Error ? err.message : 'Firebase initialization error.');
        setAuthLoading(false);
      });

    return () => {
      mounted = false;
      unsubAuth?.();
      unsubDb?.();
    };
  }, []);

  const formatSignInError = (err: unknown): string => {
    const code =
      err && typeof err === 'object' && 'code' in err ? String((err as { code?: string }).code) : '';
    if (code === 'auth/unauthorized-domain' && typeof window !== 'undefined') {
      return `Domain "${window.location.hostname}" is not authorized in Firebase Authentication. Add this domain under Firebase Console → Authentication → Settings → Authorized domains.`;
    }
    if (code === 'auth/popup-closed-by-user') {
      return 'Sign-in popup was closed. Try again or tap "Sign in via Redirect (Mobile Fallback)".';
    }
    return err instanceof Error ? err.message : 'Google Sign-In cancelled or blocked.';
  };

  const handleGoogleSignIn = async () => {
    if (!fb) return;
    setAuthError(null);
    setAuthLoading(true);
    try {
      await signInWithPopup(fb.auth, fb.googleProvider);
    } catch (err) {
      const code =
        err && typeof err === 'object' && 'code' in err ? String((err as { code?: string }).code) : '';
      if (
        code === 'auth/popup-blocked' ||
        code === 'auth/operation-not-supported-in-this-environment'
      ) {
        try {
          await signInWithRedirect(fb.auth, fb.googleProvider);
          return;
        } catch (redirectErr) {
          setAuthError(formatSignInError(redirectErr));
          setAuthLoading(false);
          return;
        }
      }
      setAuthError(formatSignInError(err));
      setAuthLoading(false);
    }
  };

  const handleGoogleRedirectSignIn = async () => {
    if (!fb) return;
    setAuthError(null);
    setAuthLoading(true);
    try {
      await signInWithRedirect(fb.auth, fb.googleProvider);
    } catch (err) {
      setAuthError(formatSignInError(err));
      setAuthLoading(false);
    }
  };

  const handleSignOut = async () => {
    if (!fb) return;
    await signOut(fb.auth);
    setActiveExamSession(null);
  };

  if (!user || !fb) {
    return (
      <AuthGate
        loading={authLoading}
        error={authError}
        onSignIn={() => void handleGoogleSignIn()}
        onRedirectSignIn={() => void handleGoogleRedirectSignIn()}
      />
    );
  }

  const displayName =
    myStudentProfile?.fullName || user.displayName || user.email?.split('@')[0] || 'Scholar';

  const activeLiveSubmission = activeExamSession
    ? submissions.find((s) => s.id === activeExamSession.submissionId) ?? null
    : null;

  const adminNav = [
    { id: 'dashboard' as AdminTab, label: 'Admin Dashboard', icon: BarChart3 },
    { id: 'users' as AdminTab, label: 'Users & Roles', icon: Users },
    { id: 'exams' as AdminTab, label: 'Exam Monitoring', icon: ClipboardList },
    { id: 'results' as AdminTab, label: 'Results & Overrides', icon: Award },
    { id: 'rankings' as AdminTab, label: 'Merit Rankings', icon: Trophy },
    { id: 'violations' as AdminTab, label: 'Violations', icon: ShieldAlert },
    { id: 'reports' as AdminTab, label: 'Reports', icon: FileBarChart },
    { id: 'settings' as AdminTab, label: 'Settings', icon: SettingsIcon },
  ];

  const teacherNav = [
    { id: 'exams' as TeacherTab, label: 'My Exams', icon: BookOpen },
    { id: 'builder' as TeacherTab, label: 'Exam Builder & OCR', icon: PlusCircle },
    { id: 'bank' as TeacherTab, label: 'Question Bank', icon: Database },
    { id: 'results' as TeacherTab, label: 'Results View', icon: Award },
  ];

  const studentNav = [
    { id: 'exams' as StudentTab, label: 'Assigned Exams', icon: BookOpen },
    { id: 'results' as StudentTab, label: 'My Results', icon: Award },
    { id: 'rankings' as StudentTab, label: 'My Rankings', icon: Trophy },
    { id: 'profile' as StudentTab, label: 'Student Profile', icon: UserCheck },
  ];

  const allowedPortals: ActivePortalView[] =
    role === 'admin'
      ? ['admin', 'teacher', 'student']
      : role === 'teacher'
      ? ['teacher', 'student']
      : ['student'];

  return (
    <div className="app-shell">
      <div
        className={`mobile-overlay ${mobileMenuOpen ? 'open' : ''}`}
        onClick={() => setMobileMenuOpen(false)}
      />

      <aside className={`sidebar ${mobileMenuOpen ? 'open' : ''}`}>
        <div className="flex-between">
          <div className="sidebar-brand">
            <div className="brand-mark">V</div>
            <div>
              <div style={{ fontWeight: 800, fontSize: 14, lineHeight: 1.2 }}>
                {settings.instituteName}
              </div>
              <div style={{ fontSize: 11, color: 'var(--sky)' }}>Web Companion</div>
            </div>
          </div>
          <button
            type="button"
            className="btn btn-sm mobile-nav-toggle"
            onClick={() => setMobileMenuOpen(false)}
          >
            <X size={16} />
          </button>
        </div>

        {/* Portal Switcher (Strictly gated by authenticated Firestore role) */}
        {allowedPortals.length > 1 && (
          <div className="card-elevated" style={{ padding: 10 }}>
            <div
              style={{
                fontSize: 10,
                fontWeight: 700,
                textTransform: 'uppercase',
                color: 'var(--text-secondary)',
                marginBottom: 8,
              }}
            >
              Active Workspace ({role})
            </div>
            <div style={{ display: 'grid', gap: 6 }}>
              {allowedPortals.map((p) => (
                <button
                  key={p}
                  type="button"
                  className={`btn btn-sm ${portalView === p ? 'btn-primary' : ''}`}
                  style={{ justifyContent: 'flex-start' }}
                  onClick={() => {
                    setActiveExamSession(null);
                    setPortalView(p);
                    setMobileMenuOpen(false);
                  }}
                >
                  <GraduationCap size={14} />
                  {p === 'admin'
                    ? 'Admin Portal'
                    : p === 'teacher'
                    ? 'Teacher Portal'
                    : 'Student Portal'}
                </button>
              ))}
            </div>
          </div>
        )}

        <nav className="nav-list">
          {portalView === 'admin' &&
            adminNav.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.id}
                  type="button"
                  className={`nav-item ${adminTab === item.id ? 'active' : ''}`}
                  onClick={() => {
                    setActiveExamSession(null);
                    setAdminTab(item.id);
                    setMobileMenuOpen(false);
                  }}
                >
                  <Icon size={17} />
                  {item.label}
                </button>
              );
            })}

          {portalView === 'teacher' &&
            teacherNav.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.id}
                  type="button"
                  className={`nav-item ${teacherTab === item.id ? 'active' : ''}`}
                  onClick={() => {
                    setActiveExamSession(null);
                    setTeacherTab(item.id);
                    setMobileMenuOpen(false);
                  }}
                >
                  <Icon size={17} />
                  {item.label}
                </button>
              );
            })}

          {portalView === 'student' &&
            studentNav.map((item) => {
              const Icon = item.icon;
              return (
                <button
                  key={item.id}
                  type="button"
                  className={`nav-item ${studentTab === item.id ? 'active' : ''}`}
                  onClick={() => {
                    setActiveExamSession(null);
                    setStudentTab(item.id);
                    setMobileMenuOpen(false);
                  }}
                >
                  <Icon size={17} />
                  {item.label}
                </button>
              );
            })}
        </nav>

        <div className="card-elevated" style={{ padding: 12 }}>
          <div style={{ fontWeight: 700, fontSize: 13 }}>{displayName}</div>
          <div style={{ fontSize: 11, color: 'var(--text-secondary)', wordBreak: 'break-all' }}>
            {user.email}
          </div>
          <div className="flex-between" style={{ marginTop: 10 }}>
            <span className="badge badge-sky">{role}</span>
            <button type="button" className="btn btn-sm btn-danger" onClick={() => void handleSignOut()}>
              <LogOut size={13} /> Sign Out
            </button>
          </div>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="flex-row">
            <button
              type="button"
              className="btn btn-sm mobile-nav-toggle"
              onClick={() => setMobileMenuOpen(true)}
            >
              <Menu size={17} />
            </button>
            <div>
              <div style={{ fontWeight: 800, fontSize: 16 }}>
                {portalView === 'admin'
                  ? 'Administrator Portal'
                  : portalView === 'teacher'
                  ? 'Teacher Studio & OCR'
                  : 'Student Examination Portal'}
              </div>
              <div style={{ fontSize: 11, color: 'var(--text-secondary)' }}>
                Live Firestore Sync · Shared with Android App
              </div>
            </div>
          </div>

          <div className="flex-row">
            <span className="badge badge-emerald">Cloud Connected</span>
          </div>
        </header>

        <main className="page-content">
          {toast && (
            <div className="banner banner-sky" role="status">
              <span>{toast}</span>
              <button type="button" className="btn btn-sm" onClick={() => setToast(null)}>
                Dismiss
              </button>
            </div>
          )}

          {activeExamSession && activeLiveSubmission ? (
            <ExamTakingView
              db={fb.db}
              exam={activeExamSession.exam}
              questions={activeExamSession.questions}
              submission={activeLiveSubmission}
              settings={settings}
              role={role}
              studentName={displayName}
              semester={myStudentProfile?.semester || 'Semester 1'}
              onExit={() => setActiveExamSession(null)}
              onNotify={notify}
            />
          ) : portalView === 'admin' && role === 'admin' ? (
            <AdminPortal
              db={fb.db}
              storage={fb.storage}
              uid={user.uid}
              adminName={displayName}
              activeTab={adminTab}
              onChangeTab={setAdminTab}
              users={users}
              teachers={teachers}
              students={students}
              exams={exams}
              submissions={submissions}
              results={results}
              rankings={rankings}
              violations={violations}
              reports={reports}
              settings={settings}
              onNotify={notify}
            />
          ) : portalView === 'teacher' && (role === 'teacher' || role === 'admin') ? (
            <TeacherPortal
              db={fb.db}
              storage={fb.storage}
              uid={user.uid}
              teacherName={displayName}
              role={role}
              activeTab={teacherTab}
              onChangeTab={setTeacherTab}
              exams={exams}
              submissions={submissions}
              results={results}
              questionBank={questionBank}
              settings={settings}
              onNotify={notify}
            />
          ) : (
            <StudentPortal
              db={fb.db}
              uid={user.uid}
              email={user.email ?? ''}
              displayName={displayName}
              role={role}
              activeTab={studentTab}
              studentProfile={myStudentProfile}
              exams={exams}
              submissions={submissions}
              results={results}
              rankings={rankings}
              settings={settings}
              onStartExam={(exam, questions, sub) =>
                setActiveExamSession({ exam, questions, submissionId: sub.id })
              }
              onNotify={notify}
            />
          )}
        </main>
      </div>
    </div>
  );
}

export default App;
