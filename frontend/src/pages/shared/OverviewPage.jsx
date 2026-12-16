import { Link } from 'react-router-dom';
import { ArrowRight, CalendarDays, HeartPulse, Users } from 'lucide-react';
import { Card, PanelState } from '../../components/UI';
import { useAuth } from '../../context/AuthContext';
import useApiData from '../../hooks/useApiData';

const configs = {
  patient: { title: 'Your health, at a glance', stats: [['Upcoming appointments', 'upcomingAppointments', CalendarDays], ['Assessments submitted', 'totalTriageSubmissions', HeartPulse], ['Unread notifications', 'unreadNotifications', Users]], actions: [['Start symptom assessment', 'assessment'], ['View appointments', 'appointments']] },
  doctor: { title: 'Your clinical overview', stats: [['Today’s appointments', 'todayAppointments', CalendarDays], ['Pending assessments', 'pendingAssessments', HeartPulse], ['Critical patients', 'criticalPatients', HeartPulse], ['Unread notifications', 'unreadNotifications', Users]], actions: [['Open patient queue', 'queue'], ['View appointments', 'appointments']] },
  nurse: { title: 'Your care team overview', stats: [['Assigned patients', 'assignedPatients', Users], ['Pending assessments', 'pendingAssessments', HeartPulse], ['Unread notifications', 'unreadNotifications', Users]], actions: [['Open patient intake', 'intake'], ['View assigned patients', 'assignments'], ['View appointments', 'appointments'], ['Record vital signs', 'vitals']] },
};

export default function OverviewPage({ role }) {
  const { user } = useAuth();
  const { data, loading, error } = useApiData(`/api/${role === 'patient' ? 'patients' : `${role}s`}/me/dashboard`);
  const config = configs[role];
  return <div>
    <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Overview</p><h1 className="text-3xl font-bold">Hello, {user?.fullName?.split(' ')[0]}</h1><p className="mt-2 text-muted">{config.title}</p>
    <PanelState loading={loading} error={error}><div className="mt-8 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">{config.stats.map(([label, key, Icon], index) => <Card key={key} className={index % 2 === 0 ? 'overview-dark-card' : ''}><Icon className="mb-6 text-teal" size={24} /><p className="text-3xl font-bold">{data?.[key] ?? '—'}</p><p className={`mt-1 text-sm ${index % 2 === 0 ? 'text-slate-300' : 'text-muted'}`}>{label}</p></Card>)}</div></PanelState>
    <div className="mt-8 grid gap-4 md:grid-cols-2">{config.actions.map(([label, path]) => <Link to={path} key={path} className="overview-action-link flex items-center justify-between rounded-card bg-navy p-6 font-semibold text-white hover:bg-blue">{label}<ArrowRight size={20} /></Link>)}</div>
    <p className="mt-10 text-xs leading-6 text-muted">Assessment results support care teams and require clinician review.</p>
  </div>;
}
