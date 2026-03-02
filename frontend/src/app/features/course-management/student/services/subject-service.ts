import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { Subject } from '../models/models/subject-model';

@Injectable({
  providedIn: 'root'
})
export class SubjectService {

  getSubjectsByCourse(courseId: number): Observable<Subject[]> {

    const subjects: Subject[] = [
      {
        id: 1,
        name: 'Introduction',
        description: 'Basics and overview of the course.',
        iconUrl: 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png',
        displayOrder: 1,
        isActive: true,
        createdAt: '2026-02-01T10:00:00',
        updatedAt: '2026-02-01T10:00:00',
        courseId: courseId,
        chapters: []
      },
      {
        id: 2,
        name: 'Core Concepts',
        description: 'Deep understanding of main concepts.',
        iconUrl: 'https://cdn-icons-png.flaticon.com/512/2910/2910791.png',
        displayOrder: 2,
        isActive: true,
        createdAt: '2026-02-02T10:00:00',
        updatedAt: '2026-02-02T10:00:00',
        courseId: courseId,
        chapters: []
      }
    ];

    return of(subjects);
  }
}