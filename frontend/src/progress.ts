export function percentage(completed: number, total: number): number {
  if (!Number.isFinite(completed) || !Number.isFinite(total) || total <= 0) return 0;
  return Math.round(Math.max(0, Math.min(completed, total)) * 100 / total);
}
