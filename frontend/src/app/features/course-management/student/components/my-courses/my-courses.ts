// import { Component, OnInit } from '@angular/core';
// import { CommonModule } from '@angular/common';
// import { CourseService } from '../../services/course-service';
// import { Course } from '../../models/models/course';
// import { Router, RouterOutlet } from '@angular/router';

// @Component({
//   selector: 'app-my-courses',
//   standalone: true,
//   imports: [CommonModule, RouterOutlet],
//   templateUrl: './my-courses.html'
// })
// export class MyCoursesComponent implements OnInit {

//   courses: Course[] = [];
//   loading = true;

//   constructor(private courseService: CourseService,
//     private router: Router
//   ) {}

//   ngOnInit(): void {
//     this.courseService.getAllCourses().subscribe({
//       next: (data) => {
//         this.courses = data;
//         this.loading = false;
//       },
//       error: (err) => {
//         console.error('Error fetching courses', err);
//         this.loading = false;
//       }
//     });
//   }

//   openCourse(courseId: number): void {
//     this.router.navigate(['/course', courseId]);
//   }

// }

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CourseService } from '../../services/course-service';
import { Course } from '../../models/models/course';
import { Router, RouterOutlet } from '@angular/router';
import { ChevronDown, ChevronRight, Home, LucideAngularModule, Radio } from 'lucide-angular';
import { SessionService } from '../../../../live_classes/services/session.service';

@Component({
  selector: 'app-my-courses',
  standalone: true,
  imports: [CommonModule, RouterOutlet, LucideAngularModule],
  templateUrl: './my-courses.html'
})
export class MyCourses implements OnInit {

  private readonly fallbackCreatedBy = 'Instructor';

  readonly RadioIcon = Radio;
  readonly ChevronDownIcon = ChevronDown;
  readonly HomeIcon = Home;
  readonly ChevronRightIcon = ChevronRight;

  courses: Array<Course & {
    thumbnailUrl?: string;
    description?: string;
    enrollmentCount?: number;
    createdBy?: string;
  }> = [];
  loading = true;

  constructor(
    private courseService: CourseService,
    private router: Router,
    private liveSession: SessionService
  ) {}

  ngOnInit(): void {
    this.courseService.getAllCourses().subscribe({
      next: (data: Course[]) => {
        this.courses = (data ?? []).map((course: Course) => {
          const raw = course as any;
          return {
            ...course,
            thumbnailUrl: raw.thumbnailUrl ?? raw.thumbnail ?? '',
            description: raw.description ?? course.subject?.description ?? '',
            enrollmentCount: raw.enrollmentCount ?? raw.studentsCount ?? 0,
            createdBy: raw.createdBy ?? raw.instructorName ?? this.fallbackCreatedBy,
          };
        });
        this.loading = false;
      },
      error: (err: unknown) => {
        console.error('Error fetching courses', err);
        this.loading = false;
      }
    });
  }

  openCourse(courseId: number): void {
    this.router.navigate(['/course', courseId]);
  }

  goToStudentDashboard(): void {
    const userIdRaw = sessionStorage.getItem('userId');
    const userId = userIdRaw ? Number(userIdRaw) : 0;
    const userName = sessionStorage.getItem('userName') ?? 'Student';

    this.liveSession.setSession({
      role: 'student',
      userId: Number.isFinite(userId) && userId > 0 ? userId : 0,
      userName,
    });

    this.router.navigate(['/student/live-classes']);
  }

}
