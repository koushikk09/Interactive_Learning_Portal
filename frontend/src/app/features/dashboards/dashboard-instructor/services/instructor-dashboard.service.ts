import { Injectable, inject, signal, computed } from '@angular/core';
import { InstructorDashboardMockService } from './instructor-dashboard-mock.service';
import { InstructorDashboardData } from '../models/instructor-dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class InstructorDashboardService {
  private mockService = inject(InstructorDashboardMockService);

  // State signals
  private dashboardData = signal<InstructorDashboardData>(this.mockService.getDashboardData());
  private isLoading = signal<boolean>(false);
  private error = signal<string | null>(null);

  // Computed signals for easy access
  readonly metrics = computed(() => this.dashboardData().metrics);
  readonly attendanceChart = computed(() => this.dashboardData().attendanceChart);
  readonly upcomingClasses = computed(() => this.dashboardData().upcomingClasses);
  readonly weakTopics = computed(() => this.dashboardData().weakTopics);
  readonly strongTopics = computed(() => this.dashboardData().strongTopics);
  readonly atRiskStudents = computed(() => this.dashboardData().atRiskStudents);
  readonly topPerformers = computed(() => this.dashboardData().topPerformers);
  readonly subjectPerformance = computed(() => this.dashboardData().subjectPerformance);
  readonly pendingDoubtsList = computed(() => this.dashboardData().pendingDoubtsList);

  // Subject performance chart data for LineChartComponent
  readonly subjectChartLabels = computed(() => {
    const scores = this.dashboardData().subjectMockTestScores || [72, 78, 70, 82, 75, 88, 80, 90, 85, 92, 95];
    const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
    return scores.map((_, i) => months[i % months.length]);
  });

  readonly subjectChartData = computed(() => {
    return this.dashboardData().subjectMockTestScores || [72, 78, 70, 82, 75, 88, 80, 90, 85, 92, 95];
  });

  // Attendance chart data for LineChartComponent
  readonly attendanceChartLabels = computed(() => {
    const attendance = this.dashboardData().attendanceChart || [];
    const count = attendance.length > 0 ? attendance.length : 7;
    const weeks = ['Week 1', 'Week 2', 'Week 3', 'Week 4', 'Week 5', 'Week 6', 'Week 7', 'Week 8'];
    return Array.from({ length: count }, (_, i) => weeks[i % weeks.length]);
  });

  readonly attendanceChartData = computed(() => {
    const attendance = this.dashboardData().attendanceChart || [];
    if (attendance.length === 0) {
      return [75, 78, 82, 80, 85, 88, 90];
    }
    return attendance.map(day => Math.round((day.present / (day.present + day.absent)) * 100));
  });

  // Status signals
  readonly loading = computed(() => this.isLoading());
  readonly hasError = computed(() => this.error() !== null);
  readonly errorMessage = computed(() => this.error());

  constructor() {
    // Initialize data - later this will be replaced with API call
    this.loadDashboardData();
  }

  /**
   * Load dashboard data
   * Currently using mock data, will be replaced with API call
   */
  loadDashboardData(): void {
    this.isLoading.set(true);
    this.error.set(null);

    // Simulate API delay
    setTimeout(() => {
      try {
        const data = this.mockService.getDashboardData();
        this.dashboardData.set(data);
        this.isLoading.set(false);
      } catch (err) {
        this.error.set('Failed to load dashboard data');
        this.isLoading.set(false);
      }
    }, 500);
  }

  /**
   * Refresh dashboard data
   * Will be used to reload data after API integration
   */
  refreshData(): void {
    this.loadDashboardData();
  }

  /**
   * Clear error state
   */
  clearError(): void {
    this.error.set(null);
  }
}
