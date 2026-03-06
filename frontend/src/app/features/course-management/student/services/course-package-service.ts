import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { CoursePackage } from '../models/models/course-package';

@Injectable({
  providedIn: 'root'
})
export class CoursePackageService {

  private courses: CoursePackage[] = [

  // =========================
  // NEET COURSES
  // =========================

  {
    id: 1,
    name: 'NEET Physics Video Lectures',
    description: 'Complete Physics video lectures for NEET preparation.',
    price: 1999,
    examType: 'NEET',
    courseType: 'VIDEO_LECTURES',
    subject: 'Physics',
    topic: 'Full Syllabus'
  },
  {
    id: 2,
    name: 'NEET Biology Test Series',
    description: 'Full-length mock tests for NEET Biology.',
    price: 1499,
    examType: 'NEET',
    courseType: 'TEST_SERIES',
    subject: 'Biology',
    topic: 'Mock Tests'
  },
  {
    id: 3,
    name: 'NEET Chemistry Worksheets',
    description: 'Practice worksheets for NEET Chemistry.',
    price: 999,
    examType: 'NEET',
    courseType: 'TEST_SERIES',
    subject: 'Chemistry',
    topic: 'Practice Sets'
  },
  {
    id: 4,
    name: 'NEET Ultimate Combo Pack',
    description: 'Video lectures + Test Series + Worksheets.',
    price: 4999,
    examType: 'NEET',
    courseType: 'COMBO',
    subject: 'All Subjects',
    topic: 'Full Access'
  },

  // =========================
  // JEE COURSES
  // =========================

  {
    id: 5,
    name: 'JEE Maths Video Lectures',
    description: 'Complete Maths video course for JEE.',
    price: 2499,
    examType: 'JEE',
    courseType: 'VIDEO_LECTURES',
    subject: 'Maths',
    topic: 'Full Syllabus'
  },
  {
    id: 6,
    name: 'JEE Advanced Complete Course',
    description: 'Advanced level mock exams for JEE.',
    price: 1999,
    examType: 'JEE',
    courseType: 'VIDEO_LECTURES',
    subject: 'All Subjects',
    topic: 'Mock Exams'
  },
  {
    id: 7,
    name: 'JEE Physics Test Generator',
    description: 'Create unlimited custom physics tests.',
    price: 1499,
    examType: 'JEE',
    courseType: 'TEST_GENERATOR',
    subject: 'Physics',
    topic: 'Custom Tests'
  },
  {
    id: 8,
    name: 'JEE Premium Combo',
    description: 'Video lectures + Test series combo + Live classes.',
    price: 5999,
    examType: 'JEE',
    courseType: 'COMBO',
    subject: 'All Subjects',
    topic: 'Premium Access'
  },

  // =========================
  // BITSAT COURSES
  // =========================

  {
    id: 9,
    name: 'BITSAT Complete Video Course',
    description: 'Comprehensive video lectures for BITSAT.',
    price: 2999,
    examType: 'BITSAT',
    courseType: 'VIDEO_LECTURES',
    subject: 'All Subjects',
    topic: 'Full Syllabus'
  },
  {
    id: 10,
    name: 'BITSAT  complete Chemistry course',
    description: 'Simulated BITSAT online tests.',
    price: 1799,
    examType: 'BITSAT',
    courseType: 'VIDEO_LECTURES',
    subject: 'All Subjects',
    topic: 'Online Mock Tests'
  },
  {
    id: 11,
    name: 'BITSAT Physics course',
    description: 'Chapter-wise worksheets for BITSAT.',
    price: 999,
    examType: 'BITSAT',
    courseType: 'VIDEO_LECTURES',
    subject: 'All Subjects',
    topic: 'Practice Questions'
  },

  // =========================
  // EAMCET COURSES
  // =========================

  {
    id: 12,
    name: 'EAMCET Video Lecture Pack',
    description: 'Recorded lectures covering EAMCET syllabus.',
    price: 1999,
    examType: 'EAMCET',
    courseType: 'VIDEO_LECTURES',
    subject: 'All Subjects',
    topic: 'Full Coverage'
  },
  {
    id: 13,
    name: 'EAMCET Test Series',
    description: 'Mock tests designed for EAMCET pattern.',
    price: 1299,
    examType: 'EAMCET',
    courseType: 'TEST_SERIES',
    subject: 'All Subjects',
    topic: 'Mock Exams'
  },
  {
    id: 14,
    name: 'EAMCET Test Generator',
    description: 'Generate unlimited custom EAMCET tests.',
    price: 999,
    examType: 'EAMCET',
    courseType: 'TEST_GENERATOR',
    subject: 'All Subjects',
    topic: 'Custom Practice'
  },
  {
    id: 15,
    name: 'EAMCET Combo Pack',
    description: 'Videos + Test Series + Worksheets.',
    price: 3999,
    examType: 'EAMCET',
    courseType: 'COMBO',
    subject: 'All Subjects',
    topic: 'Complete Bundle'
  }

];

  constructor() {}

  // ✅ Filter by exam and type
 getCoursesByExamAndType(exam: string, type: string): Observable<CoursePackage[]> {
  return of(this.courses.filter(
    course =>
      course.examType.toLowerCase() === exam.toLowerCase() &&
      course.courseType.toLowerCase().includes(type.toLowerCase())
  ));
}
}