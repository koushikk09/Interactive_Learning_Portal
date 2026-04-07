/**
 * @author srujana
 * @purpose Test Report Response model matching backend TestReportResponse.java
 * Matches GET /api/analytics/test-report/{attemptId} response
 */

// Test metadata (TestInfoDTO)
export interface TestInfoDTO {
  attemptId: number;
  testId: number;
  testName: string;
  examId: number;
  examName: string;
  courseId: number;
  courseName: string;
  submittedAt: string;
  durationMinutes: number;
}

// Summary statistics (SummaryDTO)
export interface SummaryDTO {
  score: number;
  total: number;
  percentage: number;
  rank?: number;
  percentile?: number;
  totalStudents?: number;
  timeTaken: number;
  maxTime: number;
  avgTimePerQuestionSeconds?: number;
  totalQuestions: number;
  attempted: number;
  correct: number;
  incorrect: number;
  unattempted: number;
  accuracy: number;
}

// Subject breakdown (SubjectBreakdownDTO)
export interface SubjectBreakdownDTO {
  subjectId: number;
  subjectName: string;
  questions: number;
  attempted: number;
  correct: number;
  wrong: number;  // Backend uses 'wrong', frontend was using 'incorrect'
  unattempted: number;
  score: number;
  maxScore: number;
  accuracy: number;
  timeTakenSeconds: number;
  avgTimePerQuestionSeconds: number;
  total?: number; // Optional for backward compatibility
}

// Difficulty distribution (DifficultyDistributionDTO)
export interface DifficultyDistributionDTO {
  easy: number;
  medium: number;
  hard: number;
}

// Difficulty breakdown for accuracy analysis (DifficultyBreakdownDTO)
export interface DifficultyBreakdownDTO {
  difficulty: string;
  questions: number;
  correct?: number;
  incorrect?: number;
  unattempted?: number;
  accuracy: number;
}

// Accuracy analysis (AccuracyAnalysisDTO)
export interface AccuracyAnalysisDTO {
  subjectAccuracy: SubjectBreakdownDTO[];
  difficultyAccuracy: DifficultyBreakdownDTO[];
}

// Subject time analysis (SubjectTimeDTO)
export interface SubjectTimeDTO {
  subject: string;
  timeMinutes: number;
}

// Chapter/Topic breakdown for weak/strong topics (ChapterBreakdownDTO)
export interface ChapterBreakdownDTO {
  name: string;  // Combined name like "Physics: Electrostatics"
  chapterId: number;
  chapterName: string;
  subjectName: string;
  accuracy: number;
  correct: number;
  total: number;
  attempted?: number;
  unattempted?: number;
}

// Main Test Report Response matching backend exactly
export interface TestReportResponse {
  test: TestInfoDTO;
  summary: SummaryDTO;
  subjects: SubjectBreakdownDTO[];
  difficultyDistribution: DifficultyDistributionDTO;
  accuracyAnalysis: AccuracyAnalysisDTO;
  subjectTimeAnalysis: SubjectTimeDTO[];
  weakTopics: ChapterBreakdownDTO[];
  strongTopics: ChapterBreakdownDTO[];
  availableSubjects: string[];  // Includes "ALL" + subject names
  hasAllSubjects: boolean;
  enrolledSubjectId: number | null;
}
