import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { Course } from '../models/models/course';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  constructor() { }

  getAllCourses(): Observable<Course[]> {

    const courses: Course[] = [
      {
        id: 1,
        title: 'JEE Main Crash Course',
        description: 'Preparation for JEE Main exam',
        thumbnailUrl: 'jee_mains.jpg',
        publishedAt: '2026-02-26 04:49:00',
        createdBy: 1,
        enrollmentCount: 120,
        createdAt: '2026-01-25T09:00:00',
        updatedAt: '2026-02-01T09:30:00',
        subjects: []
      },
      {
        id: 2,
        title: 'BITSAT Comprehensive Course',
        description: 'Preparation for BITSAT exam',
        thumbnailUrl: 'bitsat_comprehensive.jpg',
        publishedAt: '2026-02-05T11:00:00',
        createdBy: 102,
        enrollmentCount: 85,
        createdAt: '2026-02-01T08:00:00',
        updatedAt: '2026-02-05T10:45:00',
        subjects: []
      },
      {
        id: 3,
        title: 'EAMCET Intensive Course',
        description: 'Preparation for EAMCET exam',
        thumbnailUrl: 'eamcet_intensive.jpg',
        publishedAt: '2026-02-10T12:00:00',
        createdBy: 103,
        enrollmentCount: 60,
        createdAt: '2026-02-05T07:30:00',
        updatedAt: '2026-02-10T11:40:00',
        subjects: []
      }
    ];

    return of(courses);
  }
}