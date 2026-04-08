import { Injectable } from '@angular/core';
import { User, UserRole, UserStatus } from '../../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserMock {
  private dummyUsers: User[] = [
    // TEACHERS - Active
    {
      id: '1',
      name: 'Dr. Priya Sharma',
      email: 'priya.sharma@university.edu',
      role: 'TEACHER',
      status: 'ACTIVE',
      joinedDate: 'Jan 15, 2023',
      coursesCount: 8,
      lastActive: '2h ago',
      avatarColor: '#10b981'
    },
    {
      id: '2',
      name: 'Prof. Arun Singh',
      email: 'arun.singh@university.edu',
      role: 'TEACHER',
      status: 'ACTIVE',
      joinedDate: 'Sep 1, 2023',
      coursesCount: 12,
      lastActive: '1h ago',
      avatarColor: '#10b981'
    },
    {
      id: '3',
      name: 'Dr. Sarah Khan',
      email: 'sarah.khan@university.edu',
      role: 'TEACHER',
      status: 'ACTIVE',
      joinedDate: 'Dec 5, 2023',
      coursesCount: 6,
      lastActive: '5h ago',
      avatarColor: '#10b981'
    },
    {
      id: '4',
      name: 'Prof. James Wilson',
      email: 'james.wilson@university.edu',
      role: 'TEACHER',
      status: 'ACTIVE',
      joinedDate: 'Mar 20, 2023',
      coursesCount: 10,
      lastActive: '30m ago',
      avatarColor: '#10b981'
    },
    // TEACHERS - Pending
    {
      id: '5',
      name: 'Dr. Emily Chen',
      email: 'emily.chen@university.edu',
      role: 'TEACHER',
      status: 'PENDING',
      joinedDate: 'Mar 15, 2026',
      coursesCount: 0,
      lastActive: 'Never',
      avatarColor: '#64748b'
    },
    {
      id: '6',
      name: 'Prof. Michael Brown',
      email: 'michael.brown@university.edu',
      role: 'TEACHER',
      status: 'PENDING',
      joinedDate: 'Apr 2, 2026',
      coursesCount: 0,
      lastActive: 'Never',
      avatarColor: '#64748b'
    },
    // STUDENTS - Active with various course counts
    {
      id: '7',
      name: 'Raj Mehta',
      email: 'raj.mehta@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Feb 1, 2024',
      coursesCount: 6,
      lastActive: '1h ago',
      avatarColor: '#3b82f6'
    },
    {
      id: '8',
      name: 'Mike Kumar',
      email: 'mike.kumar@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Nov 23, 2023',
      coursesCount: 3,
      lastActive: '30m ago',
      avatarColor: '#3b82f6'
    },
    {
      id: '9',
      name: 'David Lee',
      email: 'david.lee@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Oct 15, 2023',
      coursesCount: 2,
      lastActive: '15d ago',
      avatarColor: '#3b82f6'
    },
    {
      id: '10',
      name: 'Neha Patel',
      email: 'neha.patel@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Jan 28, 2024',
      coursesCount: 4,
      lastActive: '4h ago',
      avatarColor: '#3b82f6'
    },
    {
      id: '11',
      name: 'Alex Johnson',
      email: 'alex.johnson@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Dec 12, 2023',
      coursesCount: 5,
      lastActive: '6h ago',
      avatarColor: '#3b82f6'
    },
    {
      id: '12',
      name: 'Sophia Martinez',
      email: 'sophia.martinez@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Aug 5, 2023',
      coursesCount: 7,
      lastActive: '1d ago',
      avatarColor: '#3b82f6'
    },
    {
      id: '13',
      name: 'Rahul Verma',
      email: 'rahul.verma@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Jul 20, 2023',
      coursesCount: 1,
      lastActive: '2d ago',
      avatarColor: '#3b82f6'
    },
    // STUDENTS - High course count edge case
    {
      id: '14',
      name: 'Ananya Desai',
      email: 'ananya.desai@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'May 10, 2023',
      coursesCount: 9,
      lastActive: '3h ago',
      avatarColor: '#3b82f6'
    },
    // STUDENTS - Inactive/Long time no login
    {
      id: '15',
      name: 'John Smith',
      email: 'john.smith@student.edu',
      role: 'STUDENT',
      status: 'ACTIVE',
      joinedDate: 'Jun 15, 2023',
      coursesCount: 2,
      lastActive: '45d ago',
      avatarColor: '#3b82f6'
    },
    // STUDENTS - Pending
    {
      id: '16',
      name: 'Lisa Wong',
      email: 'lisa.wong@student.edu',
      role: 'STUDENT',
      status: 'PENDING',
      joinedDate: 'Apr 5, 2026',
      coursesCount: 0,
      lastActive: 'Never',
      avatarColor: '#64748b'
    },
    {
      id: '17',
      name: 'Karan Malhotra',
      email: 'karan.malhotra@student.edu',
      role: 'STUDENT',
      status: 'PENDING',
      joinedDate: 'Apr 6, 2026',
      coursesCount: 0,
      lastActive: 'Never',
      avatarColor: '#64748b'
    },
    {
      id: '18',
      name: 'Emma Thompson',
      email: 'emma.thompson@student.edu',
      role: 'STUDENT',
      status: 'PENDING',
      joinedDate: 'Mar 28, 2026',
      coursesCount: 0,
      lastActive: 'Never',
      avatarColor: '#64748b'
    },
    // PARENTS - Active
    {
      id: '19',
      name: 'Anita Gupta',
      email: 'anita.gupta@email.com',
      role: 'PARENT',
      status: 'ACTIVE',
      joinedDate: 'Feb 10, 2024',
      coursesCount: 0,
      lastActive: '3d ago',
      avatarColor: '#a855f7'
    },
    {
      id: '20',
      name: 'Robert Williams',
      email: 'robert.williams@email.com',
      role: 'PARENT',
      status: 'ACTIVE',
      joinedDate: 'Jan 5, 2024',
      coursesCount: 0,
      lastActive: '1w ago',
      avatarColor: '#a855f7'
    },
    {
      id: '21',
      name: 'Mary Johnson',
      email: 'mary.johnson@email.com',
      role: 'PARENT',
      status: 'ACTIVE',
      joinedDate: 'Sep 12, 2023',
      coursesCount: 0,
      lastActive: '5d ago',
      avatarColor: '#a855f7'
    },
    {
      id: '22',
      name: 'Suresh Iyer',
      email: 'suresh.iyer@email.com',
      role: 'PARENT',
      status: 'ACTIVE',
      joinedDate: 'Nov 30, 2023',
      coursesCount: 0,
      lastActive: '12h ago',
      avatarColor: '#a855f7'
    },
    // PARENTS - Pending
    {
      id: '23',
      name: 'Jennifer Davis',
      email: 'jennifer.davis@email.com',
      role: 'PARENT',
      status: 'PENDING',
      joinedDate: 'Apr 1, 2026',
      coursesCount: 0,
      lastActive: 'Never',
      avatarColor: '#64748b'
    },
    {
      id: '24',
      name: 'Vikram Rao',
      email: 'vikram.rao@email.com',
      role: 'PARENT',
      status: 'PENDING',
      joinedDate: 'Mar 25, 2026',
      coursesCount: 0,
      lastActive: 'Never',
      avatarColor: '#64748b'
    },
    // Edge case - Very old account
    {
      id: '25',
      name: 'Admin Test',
      email: 'admin@test.com',
      role: 'TEACHER',
      status: 'ACTIVE',
      joinedDate: 'Jan 1, 2022',
      coursesCount: 15,
      lastActive: '1y ago',
      avatarColor: '#ef4444'
    }
  ];

  getUsers(role: UserRole | 'ALL', status: UserStatus | 'ALL', search: string): User[] {
    let users = [...this.dummyUsers];
    const searchTerm = search.toLowerCase();

    if (role !== 'ALL') {
      users = users.filter(u => u.role === role);
    }

    if (status !== 'ALL') {
      users = users.filter(u => u.status === status);
    }

    if (searchTerm) {
      users = users.filter(u => 
        u.name.toLowerCase().includes(searchTerm) || 
        u.email.toLowerCase().includes(searchTerm)
      );
    }

    return users;
  }

  getMetrics() {
    return {
      total: this.dummyUsers.length,
      active: this.dummyUsers.filter(u => u.status === 'ACTIVE').length,
      pending: this.dummyUsers.filter(u => u.status === 'PENDING').length
    };
  }
}
