export interface AdminDashboardMetrics {
  totalUsers: number;
  totalStudents: number;
  totalTeachers: number;
  activeCourses: number;
  monthlyRevenue: number;
  trends: {
    users: string;
    students: string;
    teachers: string;
    courses: string;
    revenue: string;
  };
}

export interface ChartDataPoint {
  label: string;
  value: number;
}

export interface TeacherPerformance {
  name: string;
  subject: string;
  doubtsSolved: number;
  topicsCovered: number;
  classesConducted: number;
  avgStudentScore: number;
}

export interface InactiveStudent {
  name: string;
  course: string;
  lastActiveTime: string;
}

export interface RecentUser {
  name: string;
  course: string;
  joinedDate: string;
}

export interface AdminDashboardData {
  metrics: AdminDashboardMetrics;
  dailyActiveUsers: ChartDataPoint[];
  studentEnrollment: ChartDataPoint[];
  courseEnrollment: ChartDataPoint[];
  teacherPerformance: TeacherPerformance[];
  inactiveStudents: InactiveStudent[];
  recentUsers: RecentUser[];
}
