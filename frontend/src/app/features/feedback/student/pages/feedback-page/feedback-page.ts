/**
 * Route-aware wrappers
 * ─────────────────────────────────────────────────────────────────
 * These thin wrapper components read route params and delegate to
 * the actual feedback components. Used when Angular's
 * withComponentInputBinding() is not enabled.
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
      <app-test-feedback />
    }
  `
})
export class TestFeedbackPageComponent implements OnInit {
  testId!: number;

  constructor(private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    this.testId = Number(this.route.snapshot.paramMap.get('testId'));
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
    this.courseId  = Number(this.route.snapshot.paramMap.get('courseId'));
    const nav      = this.router.getCurrentNavigation();
    this.courseName = nav?.extras?.state?.['courseName'];
  }

  goBack(): void {
    this.router.navigate(['/student/my-courses']);
  }
}