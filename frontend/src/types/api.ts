export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message?: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export type UserRole = 'SUPER_ADMIN' | 'CLINIC_ADMIN' | 'RECEPTIONIST' | 'DOCTOR';
export type AppointmentStatus = 'SCHEDULED' | 'COMPLETED' | 'CANCELLED' | 'NO_SHOW' | 'RESCHEDULED';

export interface AuthUser {
  id: string;
  email: string;
  fullName: string;
  role: UserRole;
  clinicId: string | null;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: AuthUser;
}

export interface DashboardResponse {
  todayScheduled: number;
  totalScheduled: number;
  completed: number;
  cancelled: number;
  noShows: number;
}

export interface Appointment {
  id: string;
  doctorId: string;
  patientId: string;
  appointmentDate: string;
  startTime: string;
  endTime: string;
  status: AppointmentStatus;
  reason?: string;
}

export interface Patient {
  id: string;
  name: string;
  phone: string;
  email?: string;
  preferredLanguage: string;
}

export interface Doctor {
  id: string;
  name: string;
  specialization: string;
  phone?: string;
  email?: string;
  consultationFee?: number;
  active: boolean;
}
