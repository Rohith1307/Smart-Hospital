import { useEffect, useRef } from 'react';

export default function ConfirmDialog({ title, children, confirmLabel, cancelLabel = 'Go back', onConfirm, onCancel }) {
  const dialogRef = useRef(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    dialog?.showModal();
    return () => dialog?.close();
  }, []);

  return <dialog ref={dialogRef} onCancel={(event) => { event.preventDefault(); onCancel(); }}
    className="confirmation-dialog w-[min(28rem,calc(100vw-2rem))] rounded-3xl border p-6 shadow-2xl"
    aria-labelledby="confirmation-title">
    <p className="text-xs font-bold uppercase tracking-[.2em] text-teal">MediCore AI</p>
    <h2 id="confirmation-title" className="mt-3 text-xl font-bold">{title}</h2>
    <p className="mt-3 leading-relaxed">{children}</p>
    <div className="mt-7 flex flex-wrap justify-end gap-3">
      <button type="button" autoFocus onClick={onCancel} className="confirmation-secondary rounded-full px-5 py-3 font-semibold">{cancelLabel}</button>
      <button type="button" onClick={onConfirm} className="confirmation-primary rounded-full px-5 py-3 font-semibold">{confirmLabel}</button>
    </div>
  </dialog>;
}
