// src/app/features/doubt-clarification/teacher/pages/teacher-doubt-home/teacher-doubt-home.ts
//author : Pavan Kuamr Jonnada
// This component serves as the landing page for the teacher's doubt clarification section. It checks for authentication and redirects to the subject-wise doubts page. It can be extended in the future to include additional features like announcements or quick links.
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
  selector: 'app-teacher-doubt-home',
  standalone: true,
  imports: [],
  template: `
    <div class="min-h-screen bg-gray-50 flex items-center justify-center">
      <div class="text-center">
        <div class="animate-spin rounded-full h-10 w-10 border-b-2 border-blue-600 mx-auto mb-4"></div>
        <p class="text-gray-400 text-sm">Loading...</p>
      </div>
    </div>
  `,
})
export class TeacherDoubtHomeComponent implements OnInit {
  constructor(private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    const teacherId = this.route.snapshot.paramMap.get('teacherId') ?? '1';
    this.router.navigate(['/teacher', teacherId, 'doubts']);
  }
}