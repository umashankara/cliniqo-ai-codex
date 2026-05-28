import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { Appointment, PaginatedResponse } from '../types/api';
import { StatusBadge } from '../components/ui/StatusBadge';

export function AppointmentsPage() {
  const [rows, setRows] = useState<Appointment[]>([]);
  useEffect(() => {
    api.get<{ data: PaginatedResponse<Appointment> }>('/appointments').then((r) => setRows(r.data.data.content)).catch(() => setRows([]));
  }, []);
  return (
    <section>
      <h1 className="text-3xl font-bold">Appointments</h1>
      <div className="mt-6 overflow-hidden rounded-lg border border-gray-200 bg-white">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 text-left text-xs uppercase text-gray-500">
            <tr><th className="p-3">Date</th><th className="p-3">Time</th><th className="p-3">Doctor</th><th className="p-3">Patient</th><th className="p-3">Status</th></tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.id} className="border-t border-gray-100">
                <td className="p-3">{row.appointmentDate}</td>
                <td className="p-3">{row.startTime}</td>
                <td className="p-3">{row.doctorId.slice(0, 8)}</td>
                <td className="p-3">{row.patientId.slice(0, 8)}</td>
                <td className="p-3"><StatusBadge status={row.status} /></td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td className="p-6 text-center text-gray-500" colSpan={5}>No appointments yet</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}
