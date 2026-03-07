import { Component,inject } from '@angular/core';
import { Observable } from 'rxjs';
import { SubjectApi } from '../../../shared/services/subject-api';
import { Router } from '@angular/router';
import { Subject } from '../../models/subject';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
@Component({
  selector: 'app-student-doubts-home',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './student-doubts-home.html',
  styleUrl: './student-doubts-home.css',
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

