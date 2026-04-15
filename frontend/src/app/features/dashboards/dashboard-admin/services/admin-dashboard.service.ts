import { Injectable, inject, signal, computed } from '@angular/core';
import { AdminDashboardMockService } from './admin-dashboard-mock.service';
import { AdminDashboardData } from '../models/admin-dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class AdminDashboardService {
  private mockService = inject(AdminDashboardMockService);

  // State signals
  private dashboardData = signal<AdminDashboardData>(this.mockService.getDashboardData());
  private isLoading = signal<boolean>(false);
  private error = signal<string | null>(null);

  // Filter signal
  readonly subjectFilter = signal<string>('All');
  readonly searchTerm = signal<string>('');

  // Computed signals
  readonly metrics = computed(() => this.dashboardData().metrics);
  readonly inactiveStudents = computed(() => this.dashboardData().inactiveStudents);
  readonly recentUsers = computed(() => this.dashboardData().recentUsers);

  // Filtered teacher performance
  readonly teacherPerformance = computed(() => {
    const allTeachers = this.dashboardData().teacherPerformance;
    const filter = this.subjectFilter();
    const search = this.searchTerm().toLowerCase();
    
    return allTeachers.filter(t => {
      const matchesFilter = filter === 'All' || t.subject === filter;
      const matchesSearch = t.name.toLowerCase().includes(search) || 
                           t.subject.toLowerCase().includes(search);
      return matchesFilter && matchesSearch;
    });
  });

  // Unique subjects for filter
  readonly subjects = computed(() => {
    const allSubjects = this.dashboardData().teacherPerformance.map(t => t.subject);
    return ['All', ...new Set(allSubjects)];
  });

  // Chart data helpers
  readonly dailyActiveUsersLabels = computed(() => 
    this.dashboardData().dailyActiveUsers.map(d => d.label)
  );
  readonly dailyActiveUsersData = computed(() => 
    this.dashboardData().dailyActiveUsers.map(d => d.value)
  );

  readonly enrollmentLabels = computed(() => 
    this.dashboardData().studentEnrollment.map(d => d.label)
  );
  readonly enrollmentData = computed(() => 
    this.dashboardData().studentEnrollment.map(d => d.value)
  );

  readonly courseEnrollmentLabels = computed(() => 
    this.dashboardData().courseEnrollment.map(d => d.label)
  );
  readonly courseEnrollmentData = computed(() => 
    this.dashboardData().courseEnrollment.map(d => d.value)
  );

  // Summaries
  readonly activeUsersSummary = computed(() => {
    const data = this.dailyActiveUsersData();
    const avg = Math.round(data.reduce((a, b) => a + b, 0) / data.length);
    const peak = Math.max(...data);
    return { avg, peak };
  });

  readonly enrollmentSummary = computed(() => {
    const data = this.enrollmentData();
    const total = data.reduce((a, b) => a + b, 0);
    const growth = '+12.5%'; // Mocked growth
    return { total, growth };
  });

  readonly courseEnrollmentSummary = computed(() => {
    const data = this.courseEnrollmentData();
    const total = data.reduce((a, b) => a + b, 0);
    const topCourse = this.dashboardData().courseEnrollment.reduce((prev, current) => 
      (prev.value > current.value) ? prev : current
    ).label;
    return { total, topCourse };
  });

  // Status signals
  readonly loading = computed(() => this.isLoading());
  readonly errorMessage = computed(() => this.error());

  constructor() {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.isLoading.set(true);
    // Simulate API delay
    setTimeout(() => {
      this.dashboardData.set(this.mockService.getDashboardData());
      this.isLoading.set(false);
    }, 500);
  }

  setSubjectFilter(subject: string): void {
    this.subjectFilter.set(subject);
  }

  setSearchTerm(term: string): void {
    this.searchTerm.set(term);
  }
}
