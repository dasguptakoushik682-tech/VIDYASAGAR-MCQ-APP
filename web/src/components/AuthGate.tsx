import {
  CheckCircle2,
  FileScan,
  GraduationCap,
  Languages,
  LogIn,
  ShieldCheck,
} from 'lucide-react';
import { FIREBASE_PROJECT_ID } from '../firebase/config';

interface AuthGateProps {
  loading: boolean;
  error: string | null;
  onSignIn: () => void;
  onRedirectSignIn?: () => void;
}

export function AuthGate({ loading, error, onSignIn, onRedirectSignIn }: AuthGateProps) {
  return (
    <div className="auth-shell">
      <div className="auth-card">
        <div className="auth-hero">
          <div>
            <span className="brand-pill">
              <GraduationCap size={15} />
              VIDYASAGAR INSTITUTE · WEB COMPANION
            </span>
            <h1 style={{ marginTop: 18 }}>
              Browser Companion for Teachers, Admins &amp; Students
            </h1>
            <p>
              Connected directly to the shared Vidyasagar Institute Firebase backend,
              Firestore database, Cloud Storage, and role-based permissions.
            </p>
          </div>

          <div className="feature-list">
            <div className="feature-item">
              <ShieldCheck size={17} />
              <span>
                <strong>Admin Governance:</strong> Monitor exams, resolve violations,
                override marks with audit logs, and export rankings.
              </span>
            </div>
            <div className="feature-item">
              <FileScan size={17} />
              <span>
                <strong>Teacher OCR Studio:</strong> Upload PDFs, images, or camera scans,
                extract questions in-browser, and manage question banks.
              </span>
            </div>
            <div className="feature-item">
              <Languages size={17} />
              <span>
                <strong>English ↔ বাংলা Bilingual Engine:</strong> Smart subject modes with
                shared Firestore translation cache parity.
              </span>
            </div>
            <div className="feature-item">
              <CheckCircle2 size={17} />
              <span>
                <strong>Student Exam Workspace:</strong> Assigned semester exams, live timer,
                bilingual switcher, results, and merit rankings.
              </span>
            </div>
          </div>
        </div>

        <div className="auth-action">
          <div>
            <h2 style={{ margin: 0, fontSize: 22, fontWeight: 700 }}>Sign in to Portal</h2>
            <p style={{ margin: '8px 0 0', fontSize: 13, color: 'var(--text-secondary)' }}>
              Sign in with your Google account. Your Admin, Teacher, or Student role is
              automatically resolved from Firestore.
            </p>
          </div>

          {error && (
            <div className="banner banner-rose" role="alert">
              <span>{error}</span>
            </div>
          )}

          <button
            type="button"
            className="btn btn-primary"
            style={{ width: '100%', minHeight: 48, fontSize: 15 }}
            onClick={onSignIn}
            disabled={loading}
          >
            <LogIn size={18} />
            {loading ? 'Signing in...' : 'Continue with Google Sign-In'}
          </button>

          {onRedirectSignIn && (
            <button
              type="button"
              className="btn"
              style={{ width: '100%' }}
              onClick={onRedirectSignIn}
              disabled={loading}
            >
              Sign in via Redirect (iPhone / Mobile Fallback)
            </button>
          )}

          <div
            className="card-elevated"
            style={{ fontSize: 12, color: 'var(--text-secondary)', lineHeight: 1.55 }}
          >
            <div>
              <strong>Firebase Project:</strong> <span className="mono">{FIREBASE_PROJECT_ID}</span>
            </div>
            <div>
              <strong>Primary Platform:</strong> Android App (Web Portal stays live-synced)
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
