import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { SessionService } from '../../services/session.service';

@Component({
  selector: 'app-role-select',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './role-select.component.html',
  styleUrls: ['./role-select.component.css'],
})
export class RoleSelectComponent {
  teacherName = 'Dr. Sharma';
  studentName = `Student${Math.floor(100 + Math.random() * 900)}`;

  constructor(
    private readonly router: Router,
    private readonly session: SessionService,
  ) {}

  enterTeacher(): void {
    this.session.setSession({
      role: 'teacher',
      userId: 101,
      userName: this.teacherName.trim() || 'Dr. Sharma',
    });
    this.router.navigate(['/live/teacher']);
  }

  enterStudent(): void {
    this.session.setSession({
      role: 'student',
      userId: Math.floor(1000 + Math.random() * 9000),
      userName: this.studentName.trim() || `Student${Math.floor(100 + Math.random() * 900)}`,
    });
    this.router.navigate(['/live/student']);
  }
}


