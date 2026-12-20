import { Component } from 'react';

export default class ErrorBoundary extends Component {
  state = { failed: false };

  static getDerivedStateFromError() {
    return { failed: true };
  }

  render() {
    if (!this.state.failed) return this.props.children;
    return <main className="grid min-h-screen place-items-center bg-canvas px-5">
      <div role="alert" className="w-full max-w-md rounded-card bg-white p-8 text-center shadow-sm">
        <h1 className="text-2xl font-bold">This page could not load</h1>
        <p className="mt-3 text-sm leading-6 text-muted">Please try again. If the problem continues, return to the home page.</p>
        <div className="mt-6 flex flex-wrap justify-center gap-3">
          <button onClick={() => this.setState({ failed: false })} className="rounded-full bg-blue px-6 py-3 text-sm font-semibold text-white">Try again</button>
          <a href="/" className="error-home-link rounded-full border border-slate-200 px-6 py-3 text-sm font-semibold">Go home</a>
        </div>
      </div>
    </main>;
  }
}
