import { useMemo, useState } from 'react';
import { LayoutDashboard, User, LogIn, Brain, ClipboardCheck, Loader } from 'lucide-react';

const API = '/api';

export default function App() {
  const [mode, setMode] = useState('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [token, setToken] = useState('');
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('start');

  const [jobDescription, setJobDescription] = useState('');
  const [skills, setSkills] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answers, setAnswers] = useState({});
  const [scoreData, setScoreData] = useState(null);
  const [isLoading, setIsLoading] = useState(false);

  const handleAuth = async () => {
    setError('');
    const endpoint = mode === 'login' ? '/auth/login' : '/auth/signup';
    try {
      const res = await fetch(API + endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password }),
      });
      const body = await res.json();
      if (!res.ok) {
        setError(typeof body === 'string' ? body : (body.message || 'Auth failed'));
        return;
      }
      setToken(body.token);
      setMode('dashboard');
      setError('');
    } catch (e) {
      setError('Network error, try again');
    }
  };

  const generateQuestions = async () => {
    if (!jobDescription.trim()) {
      setError('Please paste a job description.');
      return;
    }
    setError('');
    setIsLoading(true);
    try {
      const res = await fetch(API + '/interview/generate', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ jobDescription }),
      });
      if (!res.ok) {
        console.error('API Error:', res.status, res.statusText);
        setError('Could not generate questions. Check if backend & Ollama are running.');
        setIsLoading(false);
        return;
      }
      const data = await res.json();
      console.log('Generated data:', data);
      
      setSkills(data.skills || []);
      setQuestions(data.questions || []);
      setCurrentIndex(0);
      setScoreData(null);
      setAnswers({});
    } catch (err) {
      console.error('Error:', err);
      setError('AI service unavailable. Ensure Ollama is running on http://localhost:11434');
    } finally {
      setIsLoading(false);
    }
  };

  const submitScore = async () => {
    const payload = { jobDescription, answers };
    const res = await fetch(API + '/interview/score', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(payload),
    });
    if (!res.ok) {
      setError('Could not score answers');
      return;
    }
    const data = await res.json();
    setScoreData(data);
  };

  const question = useMemo(() => questions[currentIndex] || '', [questions, currentIndex]);

  if (mode !== 'dashboard' || !token) {
    return (
      <div className="min-h-screen bg-[#020617] text-slate-100 flex items-center justify-center p-4">
        <div className="w-full max-w-md rounded-3xl border border-slate-700 bg-gradient-to-br from-[#0f172a] via-[#111827] to-[#020617] p-6 shadow-2xl shadow-indigo-900/30 backdrop-blur-xl">
          <div className="mb-6 text-center">
            <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-full bg-indigo-500 text-white"><LogIn className="h-5 w-5" /></div>
            <h1 className="text-2xl font-bold text-white">HireSense AI</h1>
            <p className="text-slate-300 mt-1">Student Mock Interview Platform</p>
            <p className="text-slate-500 text-xs mt-2">Backend: http://localhost:8080</p>
          </div>
          <div className="space-y-3">
            <div className="rounded-xl border border-slate-700 bg-slate-900 p-3">
              <label className="text-xs uppercase tracking-wide text-slate-400">Email</label>
              <input value={email} onChange={(e) => setEmail(e.target.value)} className="mt-1 w-full rounded-lg border border-slate-600 bg-[#020617] p-2 text-sm text-slate-200" placeholder="student@school.edu" />
            </div>
            <div className="rounded-xl border border-slate-700 bg-slate-900 p-3">
              <label className="text-xs uppercase tracking-wide text-slate-400">Password</label>
              <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} className="mt-1 w-full rounded-lg border border-slate-600 bg-[#020617] p-2 text-sm text-slate-200" placeholder="••••••••" />
              <p className="text-xs text-slate-500 mt-2">Demo: admin@demo.com / password</p>
            </div>
            {error ? <div className="rounded-lg bg-rose-900/40 p-2 text-xs text-rose-200">{error}</div> : null}
            <button onClick={handleAuth} className="w-full rounded-xl bg-gradient-to-r from-[#38bdf8] to-[#818cf8] px-4 py-2 text-sm font-semibold text-slate-900 hover:opacity-95">{mode === 'login' ? 'Login' : 'Create account'}</button>
            <button onClick={() => setMode(mode === 'login' ? 'signup' : 'login')} className="w-full rounded-xl border border-slate-600 px-4 py-2 text-xs text-slate-300 hover:border-indigo-300">{mode === 'login' ? 'New student? Sign up' : 'Already have account? Login'}</button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#020617] text-slate-100 p-3 md:p-6">
      <div className="mx-auto max-w-6xl space-y-4">
        <header className="rounded-2xl border border-slate-700 bg-gradient-to-r from-[#0f172a] via-[#111827] to-[#020617] p-4 md:p-5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <p className="text-xs uppercase tracking-widest text-[#38bdf8]">HireSense AI</p>
              <h1 className="text-2xl font-bold text-white">Student Mock Interview</h1>
              <p className="text-slate-300">Deep Space mode for interview readiness.</p>
            </div>
            <div className="inline-flex items-center gap-2 rounded-xl border border-slate-600 bg-slate-900 px-3 py-2 text-xs text-slate-200">
              <User className="h-4 w-4 text-[#38bdf8]" /> {localStorage.getItem('email') || email}
            </div>
          </div>
        </header>

        <div className="grid gap-4 lg:grid-cols-4">
          <aside className="rounded-2xl border border-slate-700 bg-[#0f172a] p-4">
            <div className="mb-3 flex items-center gap-2 text-[#38bdf8]"><LayoutDashboard className="h-4 w-4" /><span className="font-semibold">Dashboard</span></div>
            <nav className="space-y-2 text-sm text-slate-200">
              <button onClick={() => setActiveTab('start')} className={`flex w-full items-center gap-2 rounded-lg px-3 py-2 text-left ${activeTab === 'start' ? 'bg-[#111827] text-[#38bdf8]' : 'hover:bg-slate-800'}`}><Brain className="h-4 w-4"/> Start Interview</button>
              <button onClick={() => setActiveTab('scores')} className={`flex w-full items-center gap-2 rounded-lg px-3 py-2 text-left ${activeTab === 'scores' ? 'bg-[#111827] text-[#38bdf8]' : 'hover:bg-slate-800'}`}><ClipboardCheck className="h-4 w-4"/> My Scores</button>
              <button onClick={() => setActiveTab('profile')} className={`flex w-full items-center gap-2 rounded-lg px-3 py-2 text-left ${activeTab === 'profile' ? 'bg-[#111827] text-[#38bdf8]' : 'hover:bg-slate-800'}`}><User className="h-4 w-4"/> Profile</button>
            </nav>
          </aside>

          <main className="lg:col-span-3 rounded-2xl border border-slate-700 bg-[#111827] p-4">
            {activeTab === 'scores' ? (
              <div className="space-y-3">
                <div className="flex items-center justify-between"><h2 className="text-lg font-semibold text-white">Latest Score</h2></div>
                {scoreData ? (
                  <div className="rounded-xl border border-indigo-500/30 bg-[#0f172a] p-3 text-slate-200">
                    <div className="text-3xl font-bold text-[#38bdf8]">{scoreData.score}/100</div>
                    <p className="mt-2 text-slate-300">{scoreData.feedback}</p>
                  </div>
                ) : <p className="text-slate-300">No interview score yet. Start one.</p>}
              </div>
            ) : activeTab === 'profile' ? (
              <div className="space-y-3">
                <h2 className="text-xl font-semibold text-white">My Profile</h2>
                <div className="rounded-xl border border-slate-700 bg-[#0f172a] p-3 text-slate-200">
                  <p><span className="font-bold text-slate-300">Email:</span> {email}</p>
                  <p className="mt-1 text-slate-400">Role: Student</p>
                  <p className="mt-1 text-slate-400">Practice mode: Step-by-step AI interview</p>
                </div>
              </div>
            ) : (
              <div className="space-y-4">
                <div className="rounded-xl border border-slate-700 bg-[#0f172a] p-3">
                  <div className="flex items-center justify-between text-slate-100">
                    <div><h2 className="text-xl font-semibold">Challenge Card</h2><p className="text-slate-400 text-sm">Paste a JD to generate questions.</p></div>
                    <small className="text-xs text-[#38bdf8]">Neural Link Connected</small>
                  </div>
                  <textarea value={jobDescription} onChange={(e) => setJobDescription(e.target.value)} rows={4} className="mt-3 w-full rounded-xl border border-slate-600 bg-[#020617] p-3 text-slate-200" placeholder="Paste the job description for interview practice"></textarea>
                  <div className="mt-3 flex flex-wrap gap-2">
                    <button 
                      onClick={generateQuestions} 
                      disabled={isLoading}
                      className={`rounded-xl px-4 py-2 text-sm font-semibold flex items-center gap-2 ${isLoading ? 'bg-slate-600 text-slate-300 cursor-not-allowed' : 'bg-gradient-to-r from-[#38bdf8] to-[#818cf8] text-slate-900 hover:opacity-90'}`}
                    >
                      {isLoading && <Loader className="h-4 w-4 animate-spin" />}
                      {isLoading ? 'Neural Link Connecting...' : 'Generate Interview Questions'}
                    </button>
                    <button onClick={() => { setJobDescription(''); setSkills([]); setQuestions([]); setCurrentIndex(0); setAnswers({}); setScoreData(null); }} className="rounded-xl border border-slate-600 px-4 py-2 text-sm text-slate-200">Reset</button>
                  </div>
                </div>

                {error ? <div className="rounded-xl border border-rose-500 bg-rose-900/20 p-2 text-sm text-rose-200">{error}</div> : null}

                {skills.length > 0 ? (
                  <div className="rounded-xl border border-slate-700 bg-[#0f172a] p-3">
                    <h3 className="font-semibold text-white mb-2">Extracted Skills</h3>
                    <div className="flex flex-wrap gap-2">
                      {skills.map((skill, idx) => (
                        <span key={idx} className="rounded-full bg-indigo-500/30 border border-indigo-500 px-3 py-1 text-sm text-[#38bdf8]">
                          {skill}
                        </span>
                      ))}
                    </div>
                  </div>
                ) : null}

                {questions.length > 0 ? (
                  <div className="rounded-xl border border-slate-700 bg-[#0f172a] p-4">
                    <div className="flex items-center justify-between"><h3 className="font-semibold text-white">Step {currentIndex + 1} of {questions.length}</h3><span className="text-xs text-slate-400">One question at a time</span></div>
                    <div className="mt-2 rounded-xl border border-slate-600 bg-[#020617] p-3 text-slate-100">
                      <p className="font-semibold text-indigo-200">Q: {question}</p>
                      <textarea value={answers[question] || ''} onChange={(e) => setAnswers({...answers, [question]: e.target.value})} rows={4} className="mt-2 w-full rounded-lg border border-slate-500 bg-[#111827] p-2 text-slate-100" placeholder="Type your answer..." />
                    </div>
                    <div className="mt-3 flex gap-2">
                      <button disabled={currentIndex === 0} onClick={() => setCurrentIndex((i) => Math.max(0, i - 1))} className="rounded-xl border border-slate-600 px-3 py-2 text-sm text-slate-200 hover:border-indigo-300">Previous</button>
                      <button disabled={currentIndex === questions.length - 1} onClick={() => setCurrentIndex((i) => Math.min(questions.length - 1, i + 1))} className="rounded-xl bg-indigo-600 px-3 py-2 text-sm font-semibold text-white">Next</button>
                      <button onClick={submitScore} className="rounded-xl bg-[#38bdf8] px-3 py-2 text-sm font-semibold text-slate-900">Submit for Scoring</button>
                    </div>
                  </div>
                ) : questions.length === 0 && !isLoading ? <p className="rounded-xl border border-slate-700 bg-[#0f172a] p-3 text-slate-300">Generate interview questions to start mock interview.</p> : null}

                {scoreData ? (
                  <div className="rounded-xl border border-indigo-500 bg-[#111827] p-3 text-slate-200">
                    <div className="text-lg font-semibold text-white">Interview Score: <span className="text-[#38bdf8]">{scoreData.score}/100</span></div>
                    <p className="mt-1 text-slate-300">{scoreData.feedback}</p>
                  </div>
                ) : null}
              </div>
            )}
          </main>
        </div>
      </div>
    </div>
  );
}

