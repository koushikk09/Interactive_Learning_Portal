import { Component,inject } from '@angular/core';
import { Observable } from 'rxjs';
import { SubjectApi } from '../../services/subject-api';
import { Router } from '@angular/router';
import { Subject } from '../../models/subject';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
@Component({
  selector: 'app-student-doubt-home',
  imports: [CommonModule],
  templateUrl: './student-doubt-home.html',
  styleUrl: './student-doubt-home.css',
})
export class StudentDoubtHome {
  private route = inject(ActivatedRoute);

  studentId = this.route.snapshot.paramMap.get('studentId');
  private subjectService = inject(SubjectApi);
  private router = inject(Router);

  subjects$: Observable<Subject[]> = this.subjectService.getAllSubjects();

 navigateToSubject(subject: Subject) {
  this.router.navigate([
    '/doubts/student',
    this.studentId,
    'subject',
    subject.id
  ]);
}
  }

