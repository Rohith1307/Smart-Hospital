import { Component } from 'react';

export default class ErrorBoundary extends Component {
  state = { failed: false };

  static getDerivedStateFromError() {
    return { failed: true };
  }

  componentDidCatch(error, info) {
    console.error('MediCore AI page error', error, info.componentStack);
  }

  componentDidUpdate(previousProps) {
    if (previousProps.resetKey !== this.props.resetKey && this.state.failed) {
      this.setState({ failed: false });
    }
  }

  render() {
    if (!this.state.failed) return this.props.children;
    return <main className="fixed inset-0 z-[100] grid min-h-screen place-items-center overflow-y-auto bg-canvas px-5">
      <div role="alert" className="w-full max-w-md rounded-card bg-white p-8 text-center shadow-sm">
        <h1 className="text-2xl font-bold">This page could not load</h1>
        <p className="mt-3 text-sm leading-6 text-muted">The page encountered an unexpected error. Reload it to try again.</p>
        <div className="mt-6 flex flex-wrap justify-center gap-3">
          <button onClick={() => window.location.reload()} className="rounded-full bg-blue px-6 py-3 text-sm font-semibold text-white">Reload page</button>
          <a href="/" className="error-home-link rounded-full border border-slate-200 px-6 py-3 text-sm font-semibold">Go home</a>
        </div>
      </div>
    </main>;
  }
}
