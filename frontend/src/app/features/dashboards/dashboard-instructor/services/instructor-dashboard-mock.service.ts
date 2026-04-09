import { Injectable } from '@angular/core';
import { InstructorDashboardData } from '../models/instructor-dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class InstructorDashboardMockService {

  getDashboardData(): InstructorDashboardData {
    return {
      metrics: {
        totalStudents: 579,
        totalStudentsTrend: '+45 this month',
        liveClasses: 12,
        liveClassesTrend: '+3 this week',
        topicsCovered: 156,
        topicsCoveredTrend: '+12 this month',
        doubtsSolved: 1284,
        doubtsSolvedTrend: '+89 this week',
        pendingDoubts: 24,
        pendingDoubtsUrgent: 8,
        avgScore: 76.5,
        avgScoreTrend: '+2.3%',
        teachingSubject: 'Mathematics',
        subjectAvgScore: '78',
        subjectHighScore: '95',
        subjectLowScore: '62',
        mockTestCount: 11
      },

      attendanceChart: [
        { day: 'Mon', present: 520, absent: 59 },
        { day: 'Tue', present: 545, absent: 34 },
        { day: 'Wed', present: 510, absent: 69 },
        { day: 'Thu', present: 535, absent: 44 },
        { day: 'Fri', present: 560, absent: 19 },
        { day: 'Sat', present: 480, absent: 99 },
        { day: 'Sun', present: 350, absent: 229 }
      ],

      upcomingClasses: [
        {
          id: '1',
          title: 'Advanced Calculus - Derivatives',
          time: 'Today, 10:00 AM',
          students: 45,
          duration: '60 min'
        },
        {
          id: '2',
          title: 'Linear Algebra - Matrices',
          time: 'Today, 2:00 PM',
          students: 32,
          duration: '90 min'
        },
        {
          id: '3',
          title: 'Differential Equations',
          time: 'Tomorrow, 9:00 AM',
          students: 28,
          duration: '60 min'
        },
        {
          id: '4',
          title: 'Probability Theory',
          time: 'Tomorrow, 3:00 PM',
          students: 35,
          duration: '60 min'
        }
      ],

      weakTopics: [
        { id: '1', name: 'Partial Derivatives', score: 45, students: 67 },
        { id: '2', name: 'Eigenvalues & Eigenvectors', score: 52, students: 54 },
        { id: '3', name: 'Fourier Series', score: 48, students: 43 },
        { id: '4', name: 'Laplace Transforms', score: 55, students: 38 }
      ],

      strongTopics: [
        { id: '1', name: 'Basic Integration', score: 92, students: 156 },
        { id: '2', name: 'Matrix Operations', score: 88, students: 142 },
        { id: '3', name: 'Limits & Continuity', score: 85, students: 138 },
        { id: '4', name: 'Vector Algebra', score: 90, students: 145 }
      ],

      atRiskStudents: [
        {
          id: '1',
          name: 'Rahul Kumar',
          avatar: 'RK',
          score: 42,
          trend: 'down',
          attendance: 45
        },
        {
          id: '2',
          name: 'Priya Sharma',
          avatar: 'PS',
          score: 48,
          trend: 'down',
          attendance: 52
        },
        {
          id: '3',
          name: 'Amit Patel',
          avatar: 'AP',
          score: 51,
          trend: 'stable',
          attendance: 58
        },
        {
          id: '4',
          name: 'Sneha Gupta',
          avatar: 'SG',
          score: 55,
          trend: 'down',
          attendance: 48
        },
        {
          id: '5',
          name: 'Vikram Singh',
          avatar: 'VS',
          score: 58,
          trend: 'stable',
          attendance: 55
        }
      ],

      topPerformers: [
        {
          id: '1',
          name: 'Ananya Desai',
          avatar: 'AD',
          score: 98,
          trend: 'up',
          attendance: 98
        },
        {
          id: '2',
          name: 'Rohan Mehta',
          avatar: 'RM',
          score: 96,
          trend: 'up',
          attendance: 95
        },
        {
          id: '3',
          name: 'Ishita Verma',
          avatar: 'IV',
          score: 94,
          trend: 'stable',
          attendance: 97
        },
        {
          id: '4',
          name: 'Karan Malhotra',
          avatar: 'KM',
          score: 93,
          trend: 'up',
          attendance: 96
        },
        {
          id: '5',
          name: 'Neha Reddy',
          avatar: 'NR',
          score: 92,
          trend: 'stable',
          attendance: 94
        }
      ],

      subjectPerformance: [
        { subject: 'Mathematics', score: 76, maxScore: 100, color: '#3b82f6' },
        { subject: 'Physics', score: 72, maxScore: 100, color: '#10b981' },
        { subject: 'Chemistry', score: 68, maxScore: 100, color: '#f59e0b' },
        { subject: 'Computer Science', score: 82, maxScore: 100, color: '#8b5cf6' }
      ],

      pendingDoubtsList: [
        {
          id: '1',
          studentName: 'Priya Sharma',
          studentAvatar: 'PS',
          question: 'How to solve partial derivatives with chain rule?',
          subject: 'Advanced Calculus',
          postedTime: '10m ago',
          isUrgent: true
        },
        {
          id: '2',
          studentName: 'Raj Malhotra',
          studentAvatar: 'RM',
          question: 'Explain eigenvalues concept with examples',
          subject: 'Linear Algebra',
          postedTime: '25m ago',
          isUrgent: false
        },
        {
          id: '3',
          studentName: 'Anita Gupta',
          studentAvatar: 'AG',
          question: 'Integration by parts steps for complex functions',
          subject: 'Calculus II',
          postedTime: '1h ago',
          isUrgent: false
        },
        {
          id: '4',
          studentName: 'David Lee',
          studentAvatar: 'DL',
          question: 'Fourier series coefficients calculation',
          subject: 'Advanced Calculus',
          postedTime: '2h ago',
          isUrgent: true
        },
        {
          id: '5',
          studentName: 'Sarah Khan',
          studentAvatar: 'SK',
          question: 'Matrix diagonalization method',
          subject: 'Linear Algebra',
          postedTime: '3h ago',
          isUrgent: false
        }
      ],

      subjectMockTestScores: [72, 78, 70, 82, 75, 88, 80, 90, 85, 92, 95]
    };
  }
}
