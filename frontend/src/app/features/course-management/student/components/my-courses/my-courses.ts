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