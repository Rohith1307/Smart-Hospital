import React, { lazy, Suspense } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './routes/ProtectedRoute';
import ErrorBoundary from './components/ErrorBoundary';
import { initializeTheme } from './utils/theme';
const LandingPage = lazy(() => import('./pages/LandingPage'));
const DashboardLayout = lazy(() => import('./layouts/DashboardLayout'));
const AuthPage = lazy(() => import('./pages/auth/AuthPage'));
const StaffRegisterPage = lazy(() => import('./pages/auth/StaffRegisterPage'));
const StaffApprovalsPage = lazy(() => import('./pages/admin/StaffApprovalsPage'));
const AccountManagementPage = lazy(() => import('./pages/admin/AccountManagementPage'));
const AdminSettingsPage = lazy(() => import('./pages/admin/AdminSettingsPage'));
const OverviewPage = lazy(() => import('./pages/shared/OverviewPage'));
const NotificationsPage = lazy(() => import('./pages/shared/NotificationsPage'));
const SettingsPage = lazy(() => import('./pages/shared/SettingsPage'));
const AssessmentPage = lazy(() => import('./pages/patient/AssessmentPage'));
const AppointmentsPage = lazy(() => import('./pages/patient/AppointmentsPage'));
const RecordsPage = lazy(() => import('./pages/patient/RecordsPage'));
const PrescriptionsPage = lazy(() => import('./pages/patient/PrescriptionsPage'));
const QueuePage = lazy(() => import('./pages/doctor/QueuePage'));
const PatientsPage = lazy(() => import('./pages/doctor/PatientsPage'));
const PatientDetailPage = lazy(() => import('./pages/doctor/PatientDetailPage'));
const DoctorAppointmentsPage = lazy(() => import('./pages/doctor/DoctorAppointmentsPage'));
const ClinicalFormPage = lazy(() => import('./pages/doctor/ClinicalFormPage'));
const VitalsPage = lazy(() => import('./pages/nurse/VitalsPage'));
const PatientLookupPage = lazy(() => import('./pages/nurse/PatientLookupPage'));
const NurseIntakePage = lazy(() => import('./pages/nurse/NurseIntakePage'));
const NurseAssignmentsPage = lazy(() => import('./pages/nurse/NurseAssignmentsPage'));
const NurseAppointmentsPage = lazy(() => import('./pages/nurse/NurseAppointmentsPage'));
import './styles/globals.css';

document.documentElement.classList.toggle('medicore-large-text', localStorage.getItem('medicore_large_text') === 'true');
initializeTheme();

// A saved sign-in tab should reopen at the public home page. In-app Sign in links
// still navigate to /login without reloading the document.
if (window.location.pathname.replace(/\/+$/, '') === '/login') {
  window.history.replaceState(window.history.state, '', '/');
}

function App() {
  return <AuthProvider><BrowserRouter><AppRoutes /></BrowserRouter></AuthProvider>;
}

function AppRoutes() {
  const location = useLocation();
  return <ErrorBoundary resetKey={location.pathname}><Suspense fallback={<div role="status" className="grid min-h-screen place-items-center text-muted">Loading…</div>}><Routes>
    <Route path="/" element={<LandingPage />} />
    <Route path="/login" element={<AuthPage mode="login" />} />
    <Route path="/register" element={<AuthPage mode="register" />} />
    <Route path="/register/staff" element={<StaffRegisterPage />} />
    <Route element={<ProtectedRoute role="ADMIN" />}><Route path="/admin/staff" element={<StaffApprovalsPage />} /><Route path="/admin/accounts" element={<AccountManagementPage />} /><Route path="/admin/settings" element={<AdminSettingsPage />} /></Route>
    <Route element={<ProtectedRoute role="PATIENT" />}><Route path="/patient" element={<DashboardLayout role="patient" />}>
      <Route index element={<OverviewPage role="patient" />} /><Route path="assessment" element={<AssessmentPage />} /><Route path="appointments" element={<AppointmentsPage />} /><Route path="records" element={<RecordsPage />} /><Route path="prescriptions" element={<PrescriptionsPage />} /><Route path="notifications" element={<NotificationsPage />} /><Route path="settings" element={<SettingsPage role="patient" />} />
    </Route></Route>
    <Route element={<ProtectedRoute role="DOCTOR" />}><Route path="/doctor" element={<DashboardLayout role="doctor" />}>
      <Route index element={<OverviewPage role="doctor" />} /><Route path="queue" element={<QueuePage />} /><Route path="patients" element={<PatientsPage />} /><Route path="patients/:id" element={<PatientDetailPage />} /><Route path="appointments" element={<DoctorAppointmentsPage />} /><Route path="consultations" element={<ClinicalFormPage type="consultations" />} /><Route path="prescriptions" element={<ClinicalFormPage type="prescriptions" />} /><Route path="notifications" element={<NotificationsPage />} /><Route path="settings" element={<SettingsPage role="doctor" />} />
    </Route></Route>
    <Route element={<ProtectedRoute role="NURSE" />}><Route path="/nurse" element={<DashboardLayout role="nurse" />}>
      <Route index element={<OverviewPage role="nurse" />} /><Route path="intake" element={<NurseIntakePage />} /><Route path="assignments" element={<NurseAssignmentsPage />} /><Route path="appointments" element={<NurseAppointmentsPage />} /><Route path="vitals" element={<VitalsPage />} /><Route path="records" element={<PatientLookupPage />} /><Route path="notifications" element={<NotificationsPage />} /><Route path="settings" element={<SettingsPage role="nurse" />} />
    </Route></Route>
    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes></Suspense></ErrorBoundary>;
}

createRoot(document.getElementById('root')).render(<React.StrictMode><App /></React.StrictMode>);
