import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { CourseService } from '../../services/instructor-course.service';
import { Course } from '../../models/course.model';

@Component({
  standalone: true,
  imports: [CommonModule],
  templateUrl: './instructor-course-list.html'
})
export class CourseListComponent implements OnInit {

  courses = signal<Course[]>([]);
  loading = signal(true);
  totalCourses = 0;
  publishedCourses = 0;
  unpublishedCourses = 0;
  publishedPercentage = 0;
  unpublishedPercentage = 0;

  constructor(
    private service: CourseService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.fetchCourses();
  }

  fetchCourses(): void {
    this.loading.set(true);

    this.service.getCoursesByTeacher().subscribe({
      next: (res) => {
        const courses = res as Course[];
        this.courses.set(courses);
        this.updateStats(courses);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Error fetching courses', err);
        this.loading.set(false);
      }
    });
  }

  private updateStats(courses: Course[]): void {
    this.totalCourses = courses.length;
    this.publishedCourses = 0;
    this.unpublishedCourses = 0;

    for (const course of courses) {
      if (course.isActive) {
        this.publishedCourses += 1;
      } else {
        this.unpublishedCourses += 1;
      }
    }

    this.publishedPercentage = this.totalCourses
      ? Math.round((this.publishedCourses / this.totalCourses) * 100)
      : 0;

    this.unpublishedPercentage = this.totalCourses
      ? Math.round((this.unpublishedCourses / this.totalCourses) * 100)
      : 0;
  }

  open(course: Course): void {

    if (!course.subjectId) {
      console.warn('No subjectId for course:', course);
      alert('This course has no subject assigned');
      return;
    }

    // ✅ Relative navigation (BEST)
    this.router.navigate(['topics', course.subjectId], {
      relativeTo: this.route
    });
  }
}
