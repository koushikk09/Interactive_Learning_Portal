import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminCourseService } from '../../services/admin-course-service';

@Component({
  selector: 'app-edit-course',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './edit-course.html'
})
export class EditCourseComponent implements OnInit {

  @Input() course: any;
  @Input() teachers: any[] = [];

  @Output() close = new EventEmitter<void>();
  @Output() updated = new EventEmitter<void>();

  editable: any = {};

  constructor(private service: AdminCourseService) {}

  ngOnInit() {
    this.editable = { ...this.course };
  }

  updateCourse() {
    this.service.updateCourse(this.editable).subscribe(() => {
      alert('Course Updated ✅');
      this.updated.emit();
      this.close.emit();
    });
  }

  deleteCourse() {
    if (!confirm('Are you sure you want to delete this course?')) return;

    this.service.deleteCourse(this.course.id).subscribe(() => {
      alert('Course Deleted 🗑️');
      this.updated.emit();
      this.close.emit();
    });
  }

  closeDialog() {
    this.close.emit();
  }
}