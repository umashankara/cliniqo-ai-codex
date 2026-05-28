import { Activity, CalendarDays, HelpCircle, LayoutDashboard, LogOut, Stethoscope, Users } from 'lucide-react';
import { NavLink, Outlet } from 'react-router-dom';
import clsx from 'clsx';
import { useAuth } from '../../context/AuthContext';

const nav = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/appointments', label: 'Appointments', icon: CalendarDays },
  { to: '/patients', label: 'Patients', icon: Users },
  { to: '/doctors', label: 'Doctors', icon: Stethoscope },
  { to: '/faqs', label: 'FAQs', icon: HelpCircle },
  { to: '/analytics', label: 'Analytics', icon: Activity },
];

export function AppLayout() {
  const { user, logout } = useAuth();
  return (
    <div className="min-h-screen bg-gray-100 text-gray-900">
      <aside className="fixed inset-y-0 left-0 hidden w-64 border-r border-gray-200 bg-white lg:block">
        <div className="border-b border-gray-200 px-6 py-5">
          <div className="text-xl font-bold">Cliniqo AI</div>
          <div className="mt-1 text-xs text-gray-500">{user?.role ?? 'Dashboard'}</div>
        </div>
        <nav className="space-y-1 p-3">
          {nav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => clsx(
                'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium',
                isActive ? 'bg-primary-50 text-primary-700' : 'text-gray-700 hover:bg-gray-50',
              )}
            >
              <item.icon size={18} />
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      <div className="lg:pl-64">
        <header className="sticky top-0 z-10 flex h-16 items-center justify-between border-b border-gray-200 bg-white px-4 lg:px-8">
          <div>
            <div className="text-sm font-semibold">{user?.fullName ?? 'Clinic team'}</div>
            <div className="text-xs text-gray-500">{user?.email}</div>
          </div>
          <button onClick={logout} className="inline-flex items-center gap-2 rounded-md border border-gray-300 px-3 py-2 text-sm text-gray-700 hover:bg-gray-50">
            <LogOut size={16} />
            Logout
          </button>
        </header>
        <main className="p-4 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
