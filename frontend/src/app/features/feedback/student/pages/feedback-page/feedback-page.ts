/**
 * Route-aware wrappers
 * ─────────────────────────────────────────────────────────────────
 * When components are navigated to via the router, @Input() alone
 * won't receive route params — you need ActivatedRoute.
 *
 * Option A (Angular 16+): enable withComponentInputBinding() in
 *   provideRouter(routes, withComponentInputBinding())
 *   → route params are automatically bound to @Input() — no wrapper needed.
 *
 * Option B: Use these thin wrapper components that read the route
 *   and delegate to the dumb feedback components.
 * ─────────────────────────────────────────────────────────────────
 */

// ── Test Feedback Route Wrapper ───────────────────────────────────────────────
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { TestFeedbackComponent } from '../../pages/test-feedback/test-feedback';

@Component({
  selector: 'app-test-feedback-page',
  standalone: true,
  imports: [TestFeedbackComponent],
  template: `
    @if (testId) {
     
    }
  `
})
export class TestFeedbackPageComponent implements OnInit {
  testId!: number;
  testName?: string;

  constructor(private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    this.testId = Number(this.route.snapshot.paramMap.get('testId'));
    // Optional: could be passed via router state
    const nav = this.router.getCurrentNavigation();
    this.testName = nav?.extras?.state?.['testName'];
  }

  goBack(): void {
    this.router.navigate(['/student/dashboard']);
  }
}

// ── Course Feedback Route Wrapper ─────────────────────────────────────────────
import { CourseFeedbackComponent } from '../../pages/course-feedback/course-feedback';

@Component({
  selector: 'app-course-feedback-page',
  standalone: true,
  imports: [CourseFeedbackComponent],
  template: `
    @if (courseId) {
      <app-course-feedback
        [courseId]="courseId"
        [courseName]="courseName"
        [onComplete]="goBack.bind(this)"
      />
    }
  `
})
export class CourseFeedbackPageComponent implements OnInit {
  courseId!: number;
  courseName?: string;

  constructor(private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    this.courseId = Number(this.route.snapshot.paramMap.get('courseId'));
    const nav = this.router.getCurrentNavigation();
    this.courseName = nav?.extras?.state?.['courseName'];
  }

  goBack(): void {
    this.router.navigate(['/student/courses']);
  }
}