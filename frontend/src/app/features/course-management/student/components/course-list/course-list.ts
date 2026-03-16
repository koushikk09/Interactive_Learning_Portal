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

  constructor(
    private route: ActivatedRoute,
    private courseService: CourseService,
    private router: Router  // <-- add Router
  ) {}

  ngOnInit(): void {

    const exam = Number(this.route.snapshot.paramMap.get('examId'));
    const type = Number(this.route.snapshot.paramMap.get('typeId'));

    this.examId.set(exam);
    this.courseTypeId.set(type);

    console.log("Exam ID:", this.examId());
    console.log("Course Type ID:", this.courseTypeId());

    this.loadCourses();
  }

  loadCourses() {
    this.courseService
      .getCourses(this.examId(), this.courseTypeId())
      .subscribe({
        next: (data) => {
          console.log("API Response:", data);
          this.courses.set(data);
        },
        error: (err) => {
          console.error("Error loading courses", err);
          console.error("Error body:", err.error);
        }
      });
  }

  buyCourse(course: Course) {
    alert(`Redirecting to payment gateway for "${course.title}"`);
    // Here you can implement real payment redirect later
  }

  goBack() {
    this.router.navigate(['/student/buy-courses']);  // <-- adjust route if needed
  }
}