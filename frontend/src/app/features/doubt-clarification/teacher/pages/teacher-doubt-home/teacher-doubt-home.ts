import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { SubjectApi as TeacherSubjectService } from '../../../shared/services/subject-api';
import { Subject } from '../../models/subject';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-teacher-doubt-home',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './teacher-doubt-home.html',
  styleUrls: ['./teacher-doubt-home.css'],
})
export class TeacherDoubtHome {

  teacherId!: number;
  teacherName = '';

  subjects$!: Observable<Subject[]>;

  constructor(
    private subjectService: TeacherSubjectService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.teacherId = Number(this.route.snapshot.paramMap.get('teacherId'));
    this.teacherName = `Teacher ${this.teacherId}`;
    this.subjects$ = this.subjectService.getAllSubjects();
  }

  selectSubject(subject: Subject) {
    this.router.navigate([
      '/doubts/teacher',
      this.teacherId,
      'subject',
      subject.id
    ]);
  }
}