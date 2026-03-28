export interface LeaderboardEntry {
  rank: number
  name: string
  score?: number
  isCurrentUser?: boolean
}

export interface LeaderboardResponse {
  totalStudents: number
  entries: LeaderboardEntry[]
}