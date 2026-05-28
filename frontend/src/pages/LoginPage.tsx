import { FormEvent, useState } from 'react';
import { Navigate } from 'react-router-dom';
import { LogIn } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export function LoginPage() {
  const { user, login } = useAuth();
  const [email, setEmail] = useState('admin@cliniqo.local');
  const [password, setPassword] = useState('Admin@123');
  const [error, setError] = useState('');

  if (user) return <Navigate to="/" replace />;

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError('');
    try {
      await login(email, password);
    } catch {
      setError('Login failed. Check your credentials and backend status.');
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-gray-100 px-4">
      <form onSubmit={submit} className="w-full max-w-sm rounded-lg border border-gray-200 bg-white p-6 shadow-sm">
        <h1 className="text-2xl font-bold text-gray-900">Cliniqo AI</h1>
        <p className="mt-1 text-sm text-gray-500">Clinic automation dashboard</p>
        <label className="mt-6 block text-sm font-medium text-gray-700">Email</label>
        <input className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm" value={email} onChange={(e) => setEmail(e.target.value)} />
        <label className="mt-4 block text-sm font-medium text-gray-700">Password</label>
        <input type="password" className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm" value={password} onChange={(e) => setPassword(e.target.value)} />
        {error && <div className="mt-3 rounded-md bg-error-50 px-3 py-2 text-sm text-error-700">{error}</div>}
        <button className="mt-5 inline-flex w-full items-center justify-center gap-2 rounded-md bg-primary-500 px-4 py-2 text-sm font-medium text-white hover:bg-primary-600">
          <LogIn size={16} />
          Login
        </button>
      </form>
    </div>
  );
}
