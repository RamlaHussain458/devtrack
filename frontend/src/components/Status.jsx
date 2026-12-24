export function Loading() {
  return (
    <p role="status" className="text-muted">
      Loading…
    </p>
  )
}

export function ErrorMessage({ error, onRetry }) {
  return (
    <div role="alert" className="rounded-xl border border-line bg-panel p-5">
      <p className="font-bold">Something went wrong</p>
      <p className="mt-1 text-muted">{error.message}</p>
      {onRetry && (
        <button onClick={() => onRetry()} className="mt-3 rounded-lg border border-accent px-3 py-1.5 text-accent">
          Try again
        </button>
      )}
    </div>
  )
}