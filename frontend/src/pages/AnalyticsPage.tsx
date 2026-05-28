import { useEffect, useState } from 'react';
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { api } from '../api/client';
import { DashboardResponse } from '../types/api';

export function AnalyticsPage() {
  const [data, setData] = useState<DashboardResponse | null>(null);
  useEffect(() => {
    api.get<{ data: DashboardResponse }>('/analytics/dashboard').then((r) => setData(r.data.data)).catch(() => setData(null));
  }, []);
  const chartData = data ? [
    { name: 'Scheduled', value: data.totalScheduled },
    { name: 'Completed', value: data.completed },
    { name: 'Cancelled', value: data.cancelled },
    { name: 'No Show', value: data.noShows },
  ] : [];
  return (
    <section>
      <h1 className="text-3xl font-bold">Analytics</h1>
      <div className="mt-6 h-80 rounded-lg border border-gray-200 bg-white p-5 shadow-sm">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="name" />
            <YAxis allowDecimals={false} />
            <Tooltip />
            <Bar dataKey="value" fill="#2563EB" radius={[4, 4, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </section>
  );
}
