import { Injectable } from '@angular/core';
import { AdminDashboardData } from '../models/admin-dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class AdminDashboardMockService {
  getDashboardData(): AdminDashboardData {
    return {
      metrics: {
        totalUsers: 15234,
        totalStudents: 12450,
        totalTeachers: 1284,
        activeCourses: 456,
        monthlyRevenue: 85420,
        trends: {
          users: '+12%',
          students: '+15%',
          teachers: '+5%',
          courses: '+8%',
          revenue: '+20%'
        }
      },
      dailyActiveUsers: [
        { label: 'Mon', value: 8500 },
        { label: 'Tue', value: 9200 },
        { label: 'Wed', value: 8800 },
        { label: 'Thu', value: 9500 },
        { label: 'Fri', value: 10200 },
        { label: 'Sat', value: 7800 },
        { label: 'Sun', value: 7200 }
      ],
      studentEnrollment: [
        { label: 'Jan', value: 450 },
        { label: 'Feb', value: 520 },
        { label: 'Mar', value: 480 },
        { label: 'Apr', value: 610 },
        { label: 'May', value: 750 },
        { label: 'Jun', value: 820 }
      ],
      courseEnrollment: [
        { label: 'Math', value: 1250 },
        { label: 'Physics', value: 980 },
        { label: 'Biology', value: 1100 },
        { label: 'Chemistry', value: 850 },
        { label: 'English', value: 1400 }
      ],
      teacherPerformance: [
        { name: 'Dr. Sarah Smith', subject: 'Mathematics', doubtsSolved: 145, topicsCovered: 12, classesConducted: 45, avgStudentScore: 88 },
        { name: 'Prof. James Wilson', subject: 'Physics', doubtsSolved: 112, topicsCovered: 10, classesConducted: 38, avgStudentScore: 84 },
        { name: 'Maria Garcia', subject: 'Biology', doubtsSolved: 168, topicsCovered: 15, classesConducted: 52, avgStudentScore: 92 },
        { name: 'Robert Chen', subject: 'Chemistry', doubtsSolved: 95, topicsCovered: 8, classesConducted: 32, avgStudentScore: 81 },
        { name: 'Emily Brown', subject: 'English', doubtsSolved: 210, topicsCovered: 18, classesConducted: 60, avgStudentScore: 89 }
      ],
      inactiveStudents: [
        { name: 'John Doe', course: 'Advanced Mathematics', lastActiveTime: '8 days ago' },
        { name: 'Alice Johnson', course: 'Physics 101', lastActiveTime: '10 days ago' },
        { name: 'Michael Ross', course: 'Organic Chemistry', lastActiveTime: '12 days ago' },
        { name: 'Emma Wilson', course: 'Literature', lastActiveTime: '15 days ago' }
      ],
      recentUsers: [
        { name: 'Oliver Twist', course: 'English Literature', joinedDate: '2 hours ago' },
        { name: 'Sophia Loren', course: 'Biology Honors', joinedDate: '5 hours ago' },
        { name: 'Liam Neeson', course: 'Action Drama', joinedDate: 'Yesterday' },
        { name: 'Ava Gardner', course: 'Classical Arts', joinedDate: 'Yesterday' }
      ]
    };
  }
}
