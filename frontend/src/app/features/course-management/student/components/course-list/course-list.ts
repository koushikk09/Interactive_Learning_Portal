import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CourseService } from '../../services/course-service';
import { Course } from '../../models/models/course';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-course-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './course-list.html'
})
export class CourseListComponent implements OnInit {

  // signals
  courses = signal<Course[]>([]);
  examId = signal<number>(0);
  courseTypeId = signal<number>(0);

  // loading + error state
  loading = signal<boolean>(false);
  errorMsg = signal<string | null>(null); // ✅ NEW (optional but useful)

  constructor(
    private route: ActivatedRoute,
    private courseService: CourseService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const exam = Number(this.route.snapshot.paramMap.get('examId'));
    const type = Number(this.route.snapshot.paramMap.get('typeId'));

    this.examId.set(exam);
    this.courseTypeId.set(type);

    this.loadCourses();
  }

  loadCourses() {

    // ✅ reset state before API call
    this.loading.set(true);
    this.errorMsg.set(null);
    this.courses.set([]); // prevents old data flash

    this.courseService
      .getCourses(this.examId(), this.courseTypeId())
      .subscribe({
        next: (data) => {
          console.log("API Response:", data);

          // ✅ Added condition: only active courses
          const activeCourses = (data || []).filter((c: any) => c.isActive === true);

          this.courses.set(activeCourses);

          this.loading.set(false);
        },
        error: (err) => {
          console.error("Error loading courses", err);

          this.errorMsg.set("Failed to load courses. Please try again.");
          this.loading.set(false);
        }
      });
  }

  getChapterCount(course: any): number {
    return course.subject?.chapters?.length || 0;
  }

  buyCourse(course: Course) {
    alert(`Redirecting to payment gateway for "${course.title}"`);
  }

  goBack() {
    this.router.navigate(['/student/buy-courses']);
  }
}