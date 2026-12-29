import React, { useState } from 'react';
import { Wallet } from 'lucide-react';
import { api } from '../api/client';

interface AuthViewProps {
  authMode: 'login' | 'register';
  setAuthMode: (mode: 'login' | 'register') => void;
  loginEmail: string;
  setLoginEmail: (val: string) => void;
  loginPassword: string;
  setLoginPassword: (val: string) => void;
  regFullName: string;
  setRegFullName: (val: string) => void;
  regEmail: string;
  setRegEmail: (val: string) => void;
  regPassword: string;
  setRegPassword: (val: string) => void;
  authError: string;
  setAuthError: (val: string) => void;
  authLoading: boolean;
  onLogin: (e: React.FormEvent) => void;
  onRegister: (e: React.FormEvent) => void;
}

export function AuthView({
  authMode,
  setAuthMode,
  loginEmail,
  setLoginEmail,
  loginPassword,
  setLoginPassword,
  regFullName,
  setRegFullName,
  regEmail,
  setRegEmail,
  regPassword,
  setRegPassword,
  authError,
  setAuthError,
  authLoading,
  onLogin,
  onRegister,
}: AuthViewProps) {
  const [forgotMode, setForgotMode] = useState(false);
  const [forgotEmail, setForgotEmail] = useState('');
  const [forgotMessage, setForgotMessage] = useState('');
  const [forgotLoading, setForgotLoading] = useState(false);

  const handleForgotPassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setForgotLoading(true);
    setForgotMessage('');
    setAuthError('');
    try {
      const res = await api.post('/auth/forgot-password', { email: forgotEmail });
      setForgotMessage(
        res.data?.message || 'If an account exists with that email, reset instructions have been sent.'
      );
    } catch {
      setAuthError('Could not process password reset request. Please try again.');
    } finally {
      setForgotLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-white flex flex-col justify-center items-center p-4">
      <div className="w-full max-w-md bg-slate-900/90 border border-slate-800 rounded-3xl p-8 shadow-2xl backdrop-blur-xl">
        <div className="flex items-center justify-center gap-3 mb-6">
          <div className="p-3 bg-brand-500/20 text-brand-400 rounded-2xl border border-brand-500/30">
            <Wallet className="w-8 h-8" />
          </div>
          <div>
            <h1 className="text-2xl font-black tracking-tight">
              Fin<span className="text-brand-400">Track</span>
            </h1>
            <p className="text-xs text-slate-400">Enterprise Personal Finance</p>
          </div>
        </div>

        {!forgotMode && (
          <div className="flex bg-slate-950 p-1 rounded-xl mb-6 border border-slate-800 text-sm font-medium">
            <button
              onClick={() => { setAuthMode('login'); setAuthError(''); }}
              className={`flex-1 py-2 rounded-lg transition-all ${
                authMode === 'login' ? 'bg-brand-600 text-white shadow' : 'text-slate-400 hover:text-white'
              }`}
            >
              Sign In
            </button>
            <button
              onClick={() => { setAuthMode('register'); setAuthError(''); }}
              className={`flex-1 py-2 rounded-lg transition-all ${
                authMode === 'register' ? 'bg-brand-600 text-white shadow' : 'text-slate-400 hover:text-white'
              }`}
            >
              Create Account
            </button>
          </div>
        )}

        {authError && (
          <div className="p-3 rounded-xl bg-red-500/10 border border-red-500/20 text-red-400 text-xs mb-4">
            {authError}
          </div>
        )}

        {forgotMessage && (
          <div className="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-400 text-xs mb-4">
            {forgotMessage}
          </div>
        )}

        {forgotMode ? (
          <form onSubmit={handleForgotPassword} className="space-y-4">
            <p className="text-xs text-slate-400">
              Enter your registered email address and we will send password reset instructions.
            </p>
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">Email Address</label>
              <input
                type="email"
                value={forgotEmail}
                onChange={(e) => setForgotEmail(e.target.value)}
                className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                placeholder="name@example.com"
                required
              />
            </div>
            <button
              type="submit"
              disabled={forgotLoading}
              className="w-full py-3 bg-brand-600 hover:bg-brand-500 font-semibold rounded-xl text-sm transition-all shadow-lg shadow-brand-500/20 disabled:opacity-50"
            >
              {forgotLoading ? 'Sending...' : 'Send Reset Instructions'}
            </button>
            <div className="pt-1 text-center">
              <button
                type="button"
                onClick={() => { setForgotMode(false); setForgotMessage(''); setAuthError(''); }}
                className="text-xs text-slate-400 hover:text-white"
              >
                ← Back to Sign In
              </button>
            </div>
          </form>
        ) : authMode === 'login' ? (
          <form onSubmit={onLogin} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">Email Address</label>
              <input
                type="email"
                value={loginEmail}
                onChange={(e) => setLoginEmail(e.target.value)}
                className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                placeholder="name@example.com"
                required
              />
            </div>
            <div>
              <div className="flex justify-between items-center mb-1.5">
                <label className="block text-xs font-semibold text-slate-300">Password</label>
                <button
                  type="button"
                  onClick={() => { setForgotMode(true); setForgotEmail(loginEmail); setAuthError(''); }}
                  className="text-[11px] text-brand-400 hover:underline"
                >
                  Forgot password?
                </button>
              </div>
              <input
                type="password"
                value={loginPassword}
                onChange={(e) => setLoginPassword(e.target.value)}
                className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                placeholder="••••••••"
                required
              />
            </div>
            <button
              type="submit"
              disabled={authLoading}
              className="w-full py-3 bg-brand-600 hover:bg-brand-500 font-semibold rounded-xl text-sm transition-all shadow-lg shadow-brand-500/20 disabled:opacity-50"
            >
              {authLoading ? 'Signing In...' : 'Sign In to Dashboard'}
            </button>
            <div className="pt-2 text-center">
              <button
                type="button"
                onClick={() => {
                  setLoginEmail('roshan@example.com');
                  setLoginPassword('Password123!');
                }}
                className="text-xs text-brand-400 hover:underline"
              >
                Auto-fill Demo Credentials
              </button>
            </div>
          </form>
        ) : (
          <form onSubmit={onRegister} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">Full Name</label>
              <input
                type="text"
                value={regFullName}
                onChange={(e) => setRegFullName(e.target.value)}
                className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                placeholder="John Doe"
                required
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">Email Address</label>
              <input
                type="email"
                value={regEmail}
                onChange={(e) => setRegEmail(e.target.value)}
                className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                placeholder="john@example.com"
                required
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">Password (min 8 chars)</label>
              <input
                type="password"
                value={regPassword}
                onChange={(e) => setRegPassword(e.target.value)}
                className="w-full px-4 py-2.5 rounded-xl bg-slate-950 border border-slate-800 focus:border-brand-500 text-sm focus:outline-none transition-colors"
                placeholder="StrongPassword123!"
                required
              />
            </div>
            <button
              type="submit"
              disabled={authLoading}
              className="w-full py-3 bg-brand-600 hover:bg-brand-500 font-semibold rounded-xl text-sm transition-all shadow-lg shadow-brand-500/20 disabled:opacity-50"
            >
              {authLoading ? 'Creating Account...' : 'Create Free Account'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
}
