"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Mail, Lock, User, ArrowRight } from "lucide-react";
import {
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  updateProfile,
  GoogleAuthProvider,
  signInWithPopup,
} from "firebase/auth";
import { auth, isFirebaseConfigured } from "@/lib/firebase";

export default function AuthPage() {
  const router = useRouter();
  const [isLogin, setIsLogin] = useState(true);
  const [email, setEmail] = useState("vishnu@destiny.app");
  const [password, setPassword] = useState("password123");
  const [name, setName] = useState("Vishnu Bharathi");
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const saveUserToMongo = async (payload: {
    uid?: string;
    email: string;
    displayName?: string;
    photoUrl?: string | null;
    provider: string;
  }) => {
    await fetch("/api/users", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        ...payload,
        platform: "web",
      }),
    });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setIsSubmitting(true);

    try {
      let uid: string | undefined;
      let displayName = name;

      if (isFirebaseConfigured && auth) {
        if (isLogin) {
          const cred = await signInWithEmailAndPassword(auth, email, password);
          uid = cred.user.uid;
          displayName = cred.user.displayName || displayName;
        } else {
          const cred = await createUserWithEmailAndPassword(auth, email, password);
          if (name.trim()) {
            await updateProfile(cred.user, { displayName: name.trim() });
          }
          uid = cred.user.uid;
        }
      }

      await saveUserToMongo({
        uid,
        email,
        displayName,
        provider: "password",
      });

      router.push("/dashboard");
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Authentication failed.");
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleGoogleLogin = async () => {
    setError(null);
    setIsSubmitting(true);
    try {
      if (!isFirebaseConfigured || !auth) {
        throw new Error(
          "Configure NEXT_PUBLIC_FIREBASE_API_KEY and NEXT_PUBLIC_FIREBASE_APP_ID in .env.local for Google Sign-In."
        );
      }
      const provider = new GoogleAuthProvider();
      const cred = await signInWithPopup(auth, provider);
      await saveUserToMongo({
        uid: cred.user.uid,
        email: cred.user.email || "",
        displayName: cred.user.displayName || undefined,
        photoUrl: cred.user.photoURL,
        provider: "google.com",
      });
      router.push("/dashboard");
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Google Sign-In failed.");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#09090b] text-[#fafafa] flex flex-col justify-center py-10 px-4 relative overflow-hidden">
      {/* Subtle Obsidian Violet ambient glow */}
      <div aria-hidden="true" className="fixed inset-0 pointer-events-none z-0 overflow-hidden">
        <div className="absolute -top-24 -right-16 w-80 h-80 rounded-full bg-violet-600/15 blur-[110px]" />
        <div className="absolute bottom-0 -left-16 w-72 h-72 rounded-full bg-indigo-600/10 blur-[110px]" />
      </div>

      <div className="relative z-10 w-full max-w-md mx-auto text-center">
        <Link href="/" className="inline-flex items-center gap-2.5 font-bold text-xl text-white tracking-tight">
          <img
            src="/stitch/destiny_logo.png"
            alt="Destiny"
            className="w-9 h-9 rounded-xl object-cover ring-1 ring-violet-500/40 bg-zinc-950"
          />
          <span>DESTINY</span>
        </Link>
        <h2 className="mt-4 text-2xl font-bold text-white tracking-tight">
          {isLogin ? "Welcome back to your crew" : "Create your Destiny account"}
        </h2>
        <p className="mt-1.5 text-sm text-zinc-400">
          {isLogin ? "Don't have an account yet?" : "Already travelling with Destiny?"}{" "}
          <button
            onClick={() => setIsLogin(!isLogin)}
            className="font-semibold text-[#a78bfa] hover:text-[#c4b5fd] transition-colors"
          >
            {isLogin ? "Sign up free" : "Log in"}
          </button>
        </p>
      </div>

      <div className="relative z-10 mt-7 w-full max-w-md mx-auto">
        <div className="obsidian-card-glow py-7 px-5 rounded-2xl border border-zinc-800/80">
          <form className="space-y-4" onSubmit={handleSubmit}>
            {!isLogin && (
              <div>
                <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-400 mb-1.5">
                  Full Name
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-zinc-500">
                    <User className="h-4 w-4" />
                  </div>
                  <input
                    type="text"
                    required
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    className="block w-full pl-10 pr-4 py-2.5 bg-[#0f0f12] border border-zinc-800 rounded-xl text-zinc-100 placeholder-zinc-500 focus:outline-none focus:ring-2 focus:ring-[#a78bfa] focus:border-transparent text-sm"
                    placeholder="Vishnu Bharathi"
                  />
                </div>
              </div>
            )}

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-400 mb-1.5">
                Email Address
              </label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-zinc-500">
                  <Mail className="h-4 w-4" />
                </div>
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="block w-full pl-10 pr-4 py-2.5 bg-[#0f0f12] border border-zinc-800 rounded-xl text-zinc-100 placeholder-zinc-500 focus:outline-none focus:ring-2 focus:ring-[#a78bfa] focus:border-transparent text-sm"
                  placeholder="you@domain.com"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wider text-zinc-400 mb-1.5">
                Password
              </label>
              <div className="relative">
                <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-zinc-500">
                  <Lock className="h-4 w-4" />
                </div>
                <input
                  type="password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="block w-full pl-10 pr-4 py-2.5 bg-[#0f0f12] border border-zinc-800 rounded-xl text-zinc-100 placeholder-zinc-500 focus:outline-none focus:ring-2 focus:ring-[#a78bfa] focus:border-transparent text-sm"
                  placeholder="••••••••"
                />
              </div>
            </div>

            {error && (
              <div className="rounded-xl bg-red-950/50 border border-red-500/30 px-4 py-2.5 text-xs text-red-300">
                {error}
              </div>
            )}

            <div>
              <button
                type="submit"
                disabled={isSubmitting}
                className="w-full flex justify-center items-center gap-2 py-3 px-4 rounded-xl text-sm font-bold text-[#0a0012] bg-[#a78bfa] hover:bg-[#c4b5fd] focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-offset-[#09090b] focus:ring-[#a78bfa] transition disabled:opacity-60"
              >
                {isSubmitting
                  ? "Saving..."
                  : isLogin
                  ? "Log In to Dashboard"
                  : "Create Account & Start Trip"}{" "}
                <ArrowRight className="w-4 h-4" />
              </button>
            </div>
          </form>

          <div className="mt-6">
            <div className="relative">
              <div className="absolute inset-0 flex items-center">
                <div className="w-full border-t border-zinc-800" />
              </div>
              <div className="relative flex justify-center text-[11px] uppercase tracking-wider">
                <span className="bg-[#121217] px-3 text-zinc-500 font-semibold">Or continue with</span>
              </div>
            </div>

            <div className="mt-5 space-y-2.5">
              <button
                type="button"
                disabled={isSubmitting}
                onClick={handleGoogleLogin}
                className="w-full flex justify-center py-2.5 px-4 border border-zinc-700/80 rounded-xl bg-[#18181f] text-sm font-semibold text-zinc-100 hover:bg-zinc-800 transition disabled:opacity-60"
              >
                Continue with Google
              </button>
              <button
                type="button"
                onClick={() => router.push("/dashboard")}
                className="w-full flex justify-center py-2.5 px-4 border border-zinc-800/80 rounded-xl bg-[#0f0f12] text-xs font-semibold text-zinc-400 hover:text-zinc-200 hover:bg-zinc-900 transition"
              >
                Instant Demo Access (Ooty Road Trip 2026)
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
