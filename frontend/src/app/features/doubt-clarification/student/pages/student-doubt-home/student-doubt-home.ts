import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Observable, map } from 'rxjs';
import { SubjectApi } from '../../services/subject-api';
import { Router, ActivatedRoute } from '@angular/router';
import { Subject } from '../../models/subject';

@Component({
  selector: 'app-student-doubt-home',
  imports: [CommonModule],
  templateUrl: './student-doubt-home.html',
  styleUrl: './student-doubt-home.css',
})
export class StudentDoubtHome {
  private route = inject(ActivatedRoute);
  private subjectService = inject(SubjectApi);
  private router = inject(Router);

  studentId = this.route.snapshot.paramMap.get('studentId');

  // ✅ FIX 4: Deduplicate by name — DB has Mathematics/Physics/Chemistry
  // repeated across multiple courses (JEE Mains, BITSAT, JEE Advanced etc.)
  // We show each unique name only once, keeping the first occurrence (lowest id)
  subjects$: Observable<Subject[]> = this.subjectService.getAllSubjects().pipe(
    map(subjects => {
      const seen = new Set<string>();
      return subjects.filter(s => {
        if (seen.has(s.name)) return false;
        seen.add(s.name);
        return true;
      });
    })
  );

  navigateToSubject(subject: Subject) {
    this.router.navigate([
      '/doubts/student',
      this.studentId,
      'subject',
      subject.id
    ]);
  }
}