export default function UserAvatar({ user, className = '' }) {
  const initial = user?.fullName?.trim()?.charAt(0)?.toUpperCase() || '?';
  return <span className={`inline-grid shrink-0 place-items-center overflow-hidden rounded-full bg-white/10 font-bold text-teal ${className}`} aria-hidden="true">
    {user?.avatarDataUrl ? <img src={user.avatarDataUrl} alt="" className="h-full w-full object-cover" /> : initial}
  </span>;
}
