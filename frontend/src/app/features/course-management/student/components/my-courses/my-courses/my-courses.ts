import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

import { isLiveViewEnabled } from '../../course-hepler';
import { Course } from '../../../models/models/course';
import { CourseGroup } from '../../../models/models/course-group';
import { CourseService } from '../../../services/course-service';

@Component({
  standalone: true,
  selector: 'app-my-courses',
  imports: [CommonModule],
  templateUrl: './my-courses.html'
})
export class MyCoursesComponent implements OnInit {
  courses: Course[] = [];
  groups: CourseGroup[] = [];

  loading = true;
  isViewEnabled = false;

  constructor(
    private courseService: CourseService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const studentId = Number(sessionStorage.getItem('userId'));

    this.courseService.getCourseGroups(studentId).subscribe({
      next: (groups) => {
        this.groups = groups;
        this.isViewEnabled = isLiveViewEnabled(groups);
        this.loadCoursesFromGroups(groups);
      },
      error: (err) => {
        console.error('Error fetching course groups', err);
        this.loading = false;
      }
    });
  }

  loadCoursesFromGroups(groups: CourseGroup[]): void {
    const subjectIds = [...new Set(groups.map(group => group.subjectId))];

    if (subjectIds.length === 0) {
      this.courses = [];
      this.loading = false;
      return;
    }

    let allCourses: Course[] = [];

    subjectIds.forEach(subjectId => {
      this.courseService.getCoursesBySubject(subjectId).subscribe({
        next: (res) => {
          allCourses = [...allCourses, ...res];
          this.courses = allCourses;
          this.loading = false;
        },
        error: (err) => {
          console.error('Error fetching courses', err);
          this.loading = false;
        }
      });
    });
  }

  openCourse(course: Course): void {
    const courseTypeId = course.courseType.id;
    const subjectId = course.subject?.id;

    switch (courseTypeId) {
      case 1:
        if (subjectId !== undefined) {
          this.router.navigate(['/student/topics', subjectId]);
        }
        break;

      case 2:
      case 3:
        break;

      case 4:
        this.router.navigate(['/student/combo', course.id]);
        break;
    }
  }

  goToLiveClasses(): void {
    if (!this.isViewEnabled) {
      return;
    }

    this.router.navigate(['/student/live-classes']);
  }
}
