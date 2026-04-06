import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { CourseService } from '../../services/instructor-course.service';
import { Course } from '../../models/course.model';

@Component({
  standalone: true,
  imports: [CommonModule],
  templateUrl: './instructor-course-list.html'
})
export class CourseListComponent implements OnInit {

  courses = signal<Course[]>([]);

  constructor(private service: CourseService, private router: Router) {}

  ngOnInit() {
    this.service.getCoursesByTeacher().subscribe(res => {
      this.courses.set(res as unknown as Course[]);
    });
  }

  open(course: Course) {
    this.router.navigate(['/instructor/topics', course.subjectId], {
      state: {
        subjectName: 'Subject',
        examName: 'Exam'
      }
    });
  }
}