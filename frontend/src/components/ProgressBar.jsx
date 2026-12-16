export default function ProgressBar({ value, max, label }) {
  const percent = max ? Math.min(100, (value / max) * 100) : 0
  return (
    <div role="progressbar" aria-label={label} aria-valuenow={value}
      aria-valuemin={0} aria-valuemax={max}
      className="h-2 rounded-full bg-line">
      <div className="h-2 rounded-full bg-done" style={{ width: `${percent}%` }} />
    </div>
  )
}