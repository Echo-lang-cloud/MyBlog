/** 刷题难度 pill（与站内朱红主色区分：绿 / 琥珀 / 深红） */
export function difficultyBadgeClass(difficulty: string | undefined | null): string {
  const u = (difficulty ?? '').toUpperCase().trim()
  const base = 'badge rounded-pill fw-semibold'
  if (u === 'EASY') return `${base} badge-difficulty-easy`
  if (u === 'MEDIUM') return `${base} badge-difficulty-medium`
  if (u === 'HARD') return `${base} badge-difficulty-hard`
  return `${base} badge-difficulty-unknown`
}
