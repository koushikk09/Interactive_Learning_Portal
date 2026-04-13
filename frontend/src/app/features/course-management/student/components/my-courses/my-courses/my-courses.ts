import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterOutlet } from '@angular/router';
import { ChevronDown, ChevronRight, Home, LucideAngularModule, Radio } from 'lucide-angular';

import { CourseService } from '../../../services/course-service';
import { SessionService } from '../../../../../live_classes/services/session.service';
import { Course } from '../../../models/models/course';

@Component({
  selector: 'app-my-courses',
  standalone: true,
  imports: [CommonModule, RouterOutlet, LucideAngularModule],
  templateUrl: './my-courses.html'
})
export class MyCourses implements OnInit {

  readonly RadioIcon = Radio;
  readonly ChevronDownIcon = ChevronDown;
  readonly HomeIcon = Home;
  readonly ChevronRightIcon = ChevronRight;

  courses: Course[] = [];
  loading = true;
  liveEnabled = false; 
  constructor(
    private courseService: CourseService,
    private router: Router,
    private route: ActivatedRoute,  
    private liveSession: SessionService
  ) { }

  ngOnInit(): void {
    const studentIdRaw = sessionStorage.getItem('studentId');
    console.log('Student ID from session:', studentIdRaw);

    if (!studentIdRaw) {
      console.error('Student ID not found in session');
      this.loading = false;
      return;
    }

    const studentId = Number(studentIdRaw);

    this.courseService.getMyCourses(studentId).subscribe({
      next: (data) => {
        this.courses = data ?? [];
        this.liveEnabled = this.calculateLiveEnabled(); 
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching courses', err);
        this.loading = false;
      }
    });
  }

  //  LIVE ENABLE LOGIC
  private calculateLiveEnabled(): boolean {
    return true;
    // if (!this.courses.length) return false;

    // const map = new Map<string, Set<number>>();

    // for (const course of this.courses) {
    //   const examId = course.exam?.id;
    //   const subjectId = course.subject?.id;
    //   const courseTypeId = course.courseType?.id;

    //   if (!examId || !subjectId || !courseTypeId) continue;

    //   const key = `${examId}_${subjectId}`;

    //   if (!map.has(key)) {
    //     map.set(key, new Set<number>());
    //   }

    //   map.get(key)!.add(courseTypeId);
    // }

    // return Array.from(map.values()).some(types =>
    //   types.has(1) && types.has(2) && types.has(3)
    // );
  }

  // OPEN COURSE
  openCourse(course: any): void {

  const subjectId = course.subject?.id || course.subjectId;
  const courseTypeId = course.courseType?.id || course.courseTypeId;

  console.log('subjectId:', subjectId);
  console.log('courseTypeId:', courseTypeId);

  if (!courseTypeId) {
    console.warn('Missing courseTypeId', course);
    return;
  }

  switch (courseTypeId) {

    case 1:
      if (!subjectId) {
        console.warn('Missing subjectId', course);
        return;
      }

      this.router.navigate(['/student/my-courses/courses', subjectId, 'topics']);
      break;

    case 2:
    case 3:
      console.log('Test/Worksheet course');
      break;

    case 4:
      this.router.navigate(['/student/my-courses/courses/combo', course.id]);
      break;

    default:
      console.warn('Unknown course type');
  }
}

  //  LIVE NAVIGATION
  goToStudentDashboard(): void {
    const studentId = Number(sessionStorage.getItem('studentId') || 0);
    const studentName = sessionStorage.getItem('userName') ?? 'Student';


    this.liveSession.setSession({
      role: 'student',
      userId: studentId > 0 ? studentId : 0,
      userName: studentName
    });

    this.router.navigate(['/student/live-classes']);
  }

  trackById(index: number, item: Course): number {
    return item.id;
  }
}