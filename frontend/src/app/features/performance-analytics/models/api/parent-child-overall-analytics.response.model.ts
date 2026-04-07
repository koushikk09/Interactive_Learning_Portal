/**
 * @author srujana
 * @purpose Parent Child Overall Analytics Response model
 * Matches GET /api/analytics/parent/child/{childId}/overall response
 * Parent's view of their child's overall academic performance
 */

export interface ParentChildOverallAnalyticsResponse {
  parentId: number;
  childId: number;
  childName: string;
  courseId: number;
  courseName: string;
  dataContext: string;
  metrics: ParentMetricsDTO;
  scoreTrend: ParentScoreTrendDTO;
  leaderboard: ParentLeaderboardDTO;
  subjectPerformance: ParentSubjectPerformanceDTO[];
  difficultyDistribution: ParentDifficultyDistributionDTO;
  subjectAccuracy: ParentSubjectAccuracyDTO[];
  difficultyAccuracy: ParentDifficultyAccuracyDTO[];
  subjectTime: ParentSubjectTimeDTO[];
  strongChapters: ParentStrongWeakChapterDTO[];
  weakChapters: ParentStrongWeakChapterDTO[];
  testTracking: ParentTestTrackingDTO;
}

export interface ParentMetricsDTO {
  rank: number;
  totalStudents: number;
  avgScore: number;
  totalMarks: number;
  accuracy: number;
  streak: number;
}

export interface ParentScoreTrendDTO {
  trend: ParentTrendItemDTO[];
  averageScore: number;
}

export interface ParentTrendItemDTO {
  attemptId: number;
  testId: number;
  testName: string;
  score: number;
  maxScore: number;
  attemptDate: string;
}

export interface ParentLeaderboardDTO {
  entries: ParentLeaderboardEntryDTO[];
}

export interface ParentLeaderboardEntryDTO {
  rank: number;
  name: string;
  isCurrentUser: boolean;
}

export interface ParentSubjectPerformanceDTO {
  subjectId: number;
  subject: string;
  avgCorrect: number;
  avgWrong: number;
  avgUnattempted: number;
  avgTime: number;
}

export interface ParentDifficultyDistributionDTO {
  easy: ParentDifficultyStatsDTO;
  medium: ParentDifficultyStatsDTO;
  hard: ParentDifficultyStatsDTO;
}

export interface ParentDifficultyStatsDTO {
  total: number;
  correct: number;
  accuracy: number;
}

export interface ParentSubjectAccuracyDTO {
  subjectId: number;
  subject: string;
  accuracy: number;
}

export interface ParentDifficultyAccuracyDTO {
  level: string;
  accuracy: number;
}

export interface ParentSubjectTimeDTO {
  subjectId: number;
  subject: string;
  avgTime: number;
}

export interface ParentStrongWeakChapterDTO {
  chapter: string;
  topics: string[];
}

export interface ParentTestTrackingDTO {
  tests: ParentTestTrackingItemDTO[];
  attempted: number;
  missed: number;
}

export interface ParentTestTrackingItemDTO {
  testId: number;
  attemptId: number | null;
  testName: string;
  date: string;
  time: string;
  score: number;
  total: number;
  status: 'ATTEMPTED' | 'MISSED';
}
