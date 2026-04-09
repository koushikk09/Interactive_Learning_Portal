export interface InstructorDashboardMetrics {
  totalStudents: number;
  totalStudentsTrend: string;
  liveClasses: number;
  liveClassesTrend: string;
  topicsCovered: number;
  topicsCoveredTrend: string;
  doubtsSolved: number;
  doubtsSolvedTrend: string;
  pendingDoubts: number;
  pendingDoubtsUrgent: number;
  avgScore: number;
  avgScoreTrend: string;
  // Subject performance summary
  teachingSubject: string;
  subjectAvgScore: string;
  subjectHighScore: string;
  subjectLowScore: string;
  mockTestCount: number;
}

export interface AttendanceData {
  day: string;
  present: number;
  absent: number;
}

export interface UpcomingClass {
  id: string;
  title: string;
  time: string;
  students: number;
  duration: string;
}

export interface Topic {
  id: string;
  name: string;
  score: number;
  students: number;
}

export interface StudentPerformance {
  id: string;
  name: string;
  avatar: string;
  score: number;
  trend: 'up' | 'down' | 'stable';
  attendance: number;
}

export interface SubjectPerformance {
  subject: string;
  score: number;
  maxScore: number;
  color: string;
}

export interface PendingDoubt {
  id: string;
  studentName: string;
  studentAvatar: string;
  question: string;
  subject: string;
  postedTime: string;
  isUrgent: boolean;
}

export interface InstructorDashboardData {
  metrics: InstructorDashboardMetrics;
  attendanceChart: AttendanceData[];
  upcomingClasses: UpcomingClass[];
  weakTopics: Topic[];
  strongTopics: Topic[];
  atRiskStudents: StudentPerformance[];
  topPerformers: StudentPerformance[];
  subjectPerformance: SubjectPerformance[];
  pendingDoubtsList: PendingDoubt[];
  subjectMockTestScores?: number[];
}
