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

  constructor(
    private service: CourseService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    this.fetchCourses();
  }

  fetchCourses() {
    this.loading.set(true);

    this.service.getCoursesByTeacher().subscribe({
      next: (res) => {
        this.courses.set(res as Course[]);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Error fetching courses', err);
        this.loading.set(false);
      }
    });
  }

  open(course: Course) {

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