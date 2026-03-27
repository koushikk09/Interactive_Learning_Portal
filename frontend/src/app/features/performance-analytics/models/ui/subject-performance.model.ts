export interface SubjectPerformance {
  subject: string;
  correct: number;
  wrong: number;
  unattempted: number;
  accuracy: number;
  timeTaken: number;
  questions: number;
}

export interface RawSubjectData {
  subjectId: number;
  subjectName: string;
  correct: number;
  incorrect: number;
  unattempted: number;
  accuracy: number;
  questions: number;
  timeTakenSeconds: number;
  avgTimePerQuestionSeconds: number;
}

export interface RawTestReport {
  test: {
    attemptId: number;
    testId: number;
    testName: string;
    examId?: number;
    examName?: string;
    courseId?: number;
    courseName?: string;
    submittedAt: string;
    durationMinutes?: number;
  };
  summary: {
    score: number;
    total: number;
    rank: number;
    totalStudents: number;
    accuracy: number;
    timeTaken: number;
    maxTime: number;
  };
  subjects: RawSubjectData[];
  difficultyDistribution: {
    easy: number;
    medium: number;
    hard: number;
  };
  weakTopics?: any[];
  strongTopics?: any[];
  accuracyAnalysis?: {
    difficultyAccuracy?: {
      difficulty: string;
      questions: number;
      correct: number;
      incorrect: number;
      accuracy: number;
    }[];
  };
}