/**
 * @author srujana
 * @purpose Parent dashboard main page component
 * This component renders the parent's analytics dashboard with multi-child filtering
 * Reuses StudentDashboard component for each child and wraps it with child selector
 */
import { Component, OnInit, signal, HostListener } from '@angular/core'
import { CommonModule } from '@angular/common'
import { StudentDashboard } from '../../../student-dashboard/pages/student-dashboard/student-dashboard'
import { ParentAnalyticsSignalStore } from '../../../../store/parent-analytics.signal-store'
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store'

@Component({
  selector: 'app-parent-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    StudentDashboard,
  ],
  templateUrl: './parent-dashboard.html',
  styleUrl: './parent-dashboard.css',
  providers: [AnalyticsSignalStore],
})
export class ParentDashboard implements OnInit {

  showChildDropdown = signal(false)
  showCourseDropdown = signal(false)

  constructor(
    public parentStore: ParentAnalyticsSignalStore,
    public analyticsStore: AnalyticsSignalStore
  ) { }

  ngOnInit() {
    // Load children for this parent (based on logged-in user)
    this.parentStore.loadChildren()
    // Load courses for the selected child
    this.loadCoursesForChild()
  }

  /** Load courses when child is selected */
  private loadCoursesForChild() {
    this.analyticsStore.loadCourses()
  }

  /** Toggle child dropdown and close course dropdown */
  toggleChildDropdown() {
    this.showChildDropdown.update(v => !v)
    if (this.showChildDropdown()) {
      this.showCourseDropdown.set(false)
    }
  }

  selectChild(childId: string) {
    this.parentStore.selectChild(childId)
    this.showChildDropdown.set(false)
    // Reload courses for the newly selected child
    this.loadCoursesForChild()
  }

  /** Toggle course dropdown and close child dropdown */
  toggleCourseDropdown() {
    this.showCourseDropdown.update(v => !v)
    if (this.showCourseDropdown()) {
      this.showChildDropdown.set(false)
    }
  }

  selectCourse(id: string) {
    this.analyticsStore.selectCourse(id)
    this.showCourseDropdown.set(false)
  }

  /** Close all dropdowns when clicking outside */
  closeAllDropdowns() {
    this.showChildDropdown.set(false)
    this.showCourseDropdown.set(false)
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent) {
    const target = event.target as HTMLElement
    const isClickInsideDropdowns = target.closest('[data-dropdown-container]')
    if (!isClickInsideDropdowns) {
      this.closeAllDropdowns()
    }
  }

}
