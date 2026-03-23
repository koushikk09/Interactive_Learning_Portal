import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-create-course',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-course.html'
})
export class CreateCourseComponent {

  @Output() close = new EventEmitter<void>();

  course: any = {
    title: '',
    description: '',
    examId: '',
    subjectId: '',
    courseTypeId: '',
    price: '',
    validityDays: ''
  };

  constructor(private http: HttpClient) {}

  cancel() {
    this.close.emit();
  }

  createCourse() {

    if (!this.course.title) {
      alert('Enter Course Name'); return;
    }
    if (!this.course.examId) {
      alert('Enter Exam Name'); return;
    }
    if (!this.course.courseTypeId) {
      alert('Select Course Type'); return;
    }
    if (!this.course.price) {
      alert('Enter Price'); return;
    }
    if (!this.course.validityDays) {
      alert('Enter Validity Days'); return;
    }

    this.http.post('http://localhost:8080/api/courses', this.course)
      .subscribe({
        next: () => {
          alert('Course Created Successfully ✅');
          this.close.emit();
        },
        error: (err) => {
          console.error(err);
          alert('Failed to create course ❌');
        }
      });
  }
}