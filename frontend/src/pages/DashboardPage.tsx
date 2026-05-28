import { useEffect, useState } from 'react';
import { CalendarCheck, CalendarClock, CircleSlash, UserCheck } from 'lucide-react';
import { api } from '../api/client';
import { DashboardResponse } from '../types/api';

const fallback: DashboardResponse = { todayScheduled: 0, totalScheduled: 0, completed: 0, cancelled: 0, noShows: 0 };

export function DashboardPage() {
  const [metrics, setMetrics] = useState(fallback);

  useEffect(() => {
    api.get<{ data: DashboardResponse }>('/analytics/dashboard').then((response) => setMetrics(response.data.data)).catch(() => setMetrics(fallback));
  }, []);

  const cards = [
    { label: 'Today', value: metrics.todayScheduled, icon: CalendarClock },
    { label: 'Scheduled', value: metrics.totalScheduled, icon: CalendarCheck },
    { label: 'Completed', value: metrics.completed, icon: UserCheck },
    { label: 'Cancelled', value: metrics.cancelled + metrics.noShows, icon: CircleSlash },
  ];

  return (
    <section>
      <h1 className="text-3xl font-bold">Dashboard</h1>
      <div className="mt-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {cards.map((card) => (
          <div key={card.label} className="rounded-lg border border-gray-200 bg-white p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="text-sm text-gray-500">{card.label}</span>
              <card.icon className="text-primary-500" size={20} />
            </div>
            <div className="mt-3 text-3xl font-bold">{card.value}</div>
          </div>
        ))}
      </div>
    </section>
  );
}
