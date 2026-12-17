import { useState } from 'react';
import { Eye, EyeOff } from 'lucide-react';

export default function PasswordField({ id, label = 'Password', className = '', ...props }) {
  const [visible, setVisible] = useState(false);
  return <div className={`text-sm font-semibold text-navy ${className}`}>
    <label htmlFor={id} className="mb-2 block">{label}</label>
    <div className="relative">
      <input {...props} id={id} type={visible ? 'text' : 'password'} className="w-full rounded-field border border-slate-200 bg-[#e4f0f3] px-4 py-3 pr-14 font-normal outline-none focus:border-teal" />
      <button type="button" className="password-visibility-button absolute inset-y-1 right-2 grid w-11 place-items-center rounded-xl" onClick={() => setVisible((current) => !current)} aria-label={visible ? 'Hide password' : 'Show password'} aria-pressed={visible} title={visible ? 'Hide password' : 'Show password'}>
        {visible ? <EyeOff size={20} aria-hidden="true" /> : <Eye size={20} aria-hidden="true" />}
      </button>
    </div>
  </div>;
}
