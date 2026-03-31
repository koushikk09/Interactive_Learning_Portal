import { Injectable, signal, computed } from '@angular/core';
import { AnalyticsApiService } from '../services/api/analytics-api.service';
import { TeacherAnalyticsResponse, StudentRanking } from '../assets/mock-data/teacher-analytics.mock';

@Injectable({
  providedIn: 'root'
})
export class TeacherAnalyticsStore {

  constructor(private api: AnalyticsApiService) { }

  private state = signal<TeacherAnalyticsResponse | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);

  // Metrics
  metrics = computed(() => this.state()?.metrics || null);
  
  // Rankings
  rankings = signal<StudentRanking[]>([]);
  
  // Top Performers
  topPerformers = computed(() => this.state()?.topPerformers || []);
  
  // At-Risk Students
  atRiskStudents = computed(() => this.state()?.atRiskStudents || []);
  
  // Charts
  attendanceTrend = computed(() => this.state()?.attendanceTrend || []);
  weakTopics = computed(() => this.state()?.weakTopics || []);
  doubtsBreakdown = computed(() => this.state()?.doubtsBreakdown || []);

  loadTeacherAnalytics(courseId: string) {
    this.loading.set(true);
    this.api.getTeacherAnalytics(courseId).subscribe({
      next: (data) => {
        this.state.set(data);
        this.rankings.set(data.rankings);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set('Failed to load teacher analytics');
        this.loading.set(false);
      }
    });
  }

  sortRankingsBy(key: keyof StudentRanking, direction: 'asc' | 'desc' = 'asc') {
    const current = [...this.rankings()];
    current.sort((a, b) => {
      const valA = a[key];
      const valB = b[key];
      if (typeof valA === 'number' && typeof valB === 'number') {
        return direction === 'asc' ? valA - valB : valB - valA;
      }
      return 0;
    });
    this.rankings.set(current);
  }
}
