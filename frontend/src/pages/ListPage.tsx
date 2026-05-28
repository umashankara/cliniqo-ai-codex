import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { Doctor, PaginatedResponse, Patient } from '../types/api';

type Row = Patient | Doctor | Record<string, unknown>;

export function ListPage({ title, endpoint }: { title: string; endpoint: string }) {
  const [rows, setRows] = useState<Row[]>([]);
  useEffect(() => {
    api.get<{ data: PaginatedResponse<Row> }>(endpoint).then((r) => setRows(r.data.data.content)).catch(() => setRows([]));
  }, [endpoint]);
  return (
    <section>
      <h1 className="text-3xl font-bold">{title}</h1>
      <div className="mt-6 overflow-hidden rounded-lg border border-gray-200 bg-white">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 text-left text-xs uppercase text-gray-500">
            <tr><th className="p-3">Name</th><th className="p-3">Details</th><th className="p-3">Status</th></tr>
          </thead>
          <tbody>
            {rows.map((row, index) => (
              <tr key={String(row.id ?? index)} className="border-t border-gray-100">
                <td className="p-3 font-medium">{String(row.name ?? row.question ?? 'Record')}</td>
                <td className="p-3 text-gray-600">{String(row.phone ?? row.specialization ?? row.category ?? '')}</td>
                <td className="p-3 text-gray-600">{String(row.active ?? row.preferredLanguage ?? '')}</td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td className="p-6 text-center text-gray-500" colSpan={3}>No records yet</td></tr>}
          </tbody>
        </table>
      </div>
    </section>
  );
}
