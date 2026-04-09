import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

import { Course } from '../models/models/course';
import { CourseGroup } from '../models/models/course-group';
import { CourseStructure } from '../models/models/course-structure';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8080/api/courses';
  private studentUrl = 'http://localhost:8080/api/students';

  constructor() {}

  getAllCourses(): Observable<Course[]> {

    // return this.http.get<Course[]>(this.baseUrl);

    return of([]);
  }

  getCourses(examId: number, courseTypeId: number): Observable<Course[]> {

    // return this.http.get<Course[]>(`${this.baseUrl}/exams/${examId}/course-types/${courseTypeId}`);

    return of([]);
  }

  // Courses by Subject (USED IN UI)
  getCoursesBySubject(subjectId: number): Observable<Course[]> {

    // return this.http.get<Course[]>(`${this.baseUrl}/subjects/${subjectId}`);

    const exam = {
      id: 1,
      name: 'JEE Main'
    };

    const data: Course[] = [
      {
        id: 1,
        title: 'Physics Crash Course',
        description: 'Complete physics preparation',
        thumbnailUrl: '',
        price: 499,
        validityDays: 30,
        isActive: true,
        enrollmentCount: 120,
        exam,
        subject: {
          id: subjectId,
          name: 'Physics',
          description: 'Complete physics preparation',
          exam,
          course: 'Physics Crash Course',
          chapters: []
        },
        subjects: [],
        courseType: { id: 1, name: 'Video Course' }
      },
      {
        id: 2,
        title: 'Physics Combo',
        description: 'Combo course',
        thumbnailUrl: '',
        price: 999,
        validityDays: 60,
        isActive: true,
        enrollmentCount: 80,
        exam,
        subject: {
          id: subjectId,
          name: 'Physics',
          description: 'Combo course',
          exam,
          course: 'Physics Combo',
          chapters: []
        },
        subjects: [],
        courseType: { id: 4, name: 'Combo Course' }
      }
    ];

    return of(data);
  }

  // Course Groups (IMPORTANT FOR BUTTON ENABLE)
  getCourseGroups(studentId: number): Observable<CourseGroup[]> {

    // return this.http.get<CourseGroup[]>(`${this.studentUrl}/${studentId}/course-groups`);

    const data: CourseGroup[] = [
      {
        examId: 1,
        subjectId: 1,
        courses: [
          { courseTypeId: 2 }, // Live
          { courseTypeId: 3 }  // Recorded
        ]
      },
      {
        examId: 1,
        subjectId: 2,
        courses: [
          { courseTypeId: 1 } // Only one -> combo disabled
        ]
      }
    ];

    return of(data);
  }

  // Combo Structure
  getCourseStructure(courseId: number): Observable<CourseStructure> {

    // return this.http.get<CourseStructure>(`${this.baseUrl}/${courseId}/structure`);

    const data: CourseStructure = {
      hasVideos: true,
      hasTests: true,
      hasWorksheets: false,
      subjects: [
        { id: 1, name: 'Physics' },
        { id: 2, name: 'Chemistry' }
      ]
    };

    return of(data);
  }
}
