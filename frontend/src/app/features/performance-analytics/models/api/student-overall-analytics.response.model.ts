/**
 * @author srujana
 * @purpose Student Overall Analytics Response model
 * Matches GET /api/analytics/student/overall response
 */

export interface StudentOverallAnalyticsResponse {
  studentId: number;
  studentName: string;
  courseId: number;
  courseName: string;
  dataContext: string;
  metrics: MetricsDTO;
  scoreTrend: ScoreTrendDTO;
  leaderboard: LeaderboardDTO;
  subjectPerformance: SubjectPerformanceDTO[];
  difficultyDistribution: DifficultyDistributionDTO;
  subjectAccuracy: SubjectAccuracyDTO[];
  difficultyAccuracy: DifficultyAccuracyDTO[];
  subjectTime: SubjectTimeDTO[];
  strongChapters: StrongWeakChapterDTO[];
  weakChapters: StrongWeakChapterDTO[];
  testTracking: TestTrackingDTO;
}

export interface MetricsDTO {
  rank: number;
  totalStudents: number;
  avgScore: number;
  totalMarks: number;
  accuracy: number;
  streak: number;
}

export interface ScoreTrendDTO {
  trend: TrendItemDTO[];
  averageScore: number;
}

export interface TrendItemDTO {
  attemptId: number;
  testId: number;
  testName: string;
  score: number;
  maxScore: number;
  attemptDate: string;
}

export interface LeaderboardDTO {
  entries: LeaderboardEntryDTO[];
}

export interface LeaderboardEntryDTO {
  rank: number;
  name: string;
  isCurrentUser: boolean;
}

export interface SubjectPerformanceDTO {
  subjectId: number;
  subject: string;
  avgCorrect: number;
  avgWrong: number;
  avgUnattempted: number;
  avgTime: number;
}

export interface DifficultyDistributionDTO {
  easy: DifficultyStatsDTO;
  medium: DifficultyStatsDTO;
  hard: DifficultyStatsDTO;
}

export interface DifficultyStatsDTO {
  total: number;
  correct: number;
  accuracy: number;
}

export interface SubjectAccuracyDTO {
  subjectId: number;
  subject: string;
  accuracy: number;
}

export interface DifficultyAccuracyDTO {
  level: string;
  accuracy: number;
}

export interface SubjectTimeDTO {
  subjectId: number;
  subject: string;
  avgTime: number;
}

export interface StrongWeakChapterDTO {
  chapter: string;
  topics: string[];
}

export interface TestTrackingDTO {
  tests: TestTrackingItemDTO[];
  attempted: number;
  missed: number;
}

export interface TestTrackingItemDTO {
  testId: number;
  attemptId: number | null;
  testName: string;
  date: string;
  time: string;
  score: number;
  total: number;
  status: 'ATTEMPTED' | 'MISSED';
}
