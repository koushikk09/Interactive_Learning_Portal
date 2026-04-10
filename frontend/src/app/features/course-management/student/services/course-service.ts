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

  const exam = {
    id: 1,
    name: 'JEE Main'
  };

  const subject = {
    id: subjectId,
    name: 'Mathematics',
    description: 'JEE Maths Preparation',
    exam,
    course: '',
    chapters: []
  };

  const data: Course[] = [

    // 🎥 VIDEO COURSE
    {
      id: 1,
      title: 'JEE Maths Video Lectures',
      description: 'Complete Maths video lectures',
      thumbnailUrl: '',
      price: 499,
      validityDays: 60,
      isActive: true,
      enrollmentCount: 200,
      exam,
      subject,
      subjects: [],
      courseType: { id: 1, name: 'Video Course' }
    },

    // 📝 WORKSHEET COURSE
    {
      id: 2,
      title: 'JEE Maths Worksheets',
      description: 'Practice worksheets for all chapters',
      thumbnailUrl: '',
      price: 299,
      validityDays: 45,
      isActive: true,
      enrollmentCount: 150,
      exam,
      subject,
      subjects: [],
      courseType: { id: 5, name: 'Worksheet Course' }
    },

    // 🧪 TEST SERIES
    {
      id: 3,
      title: 'JEE Maths Test Series',
      description: 'Chapter-wise + full tests',
      thumbnailUrl: '',
      price: 399,
      validityDays: 90,
      isActive: true,
      enrollmentCount: 180,
      exam,
      subject,
      subjects: [],
      courseType: { id: 3, name: 'Test Series' }
    },

    // 📦 COMBO COURSE
    {
      id: 4,
      title: 'JEE Maths Complete Combo',
      description: 'Video + Tests + Worksheets',
      thumbnailUrl: '',
      price: 999,
      validityDays: 120,
      isActive: true,
      enrollmentCount: 300,
      exam,
      subject: null, // ✅ combo → multiple subjects
      subjects: [subject], // ✅ important for combo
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
