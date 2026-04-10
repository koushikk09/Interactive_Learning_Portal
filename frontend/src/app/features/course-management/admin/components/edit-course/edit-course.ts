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
  @Input() teacherMap: { [key: number]: string } = {};

  @Output() close = new EventEmitter<void>();
  @Output() updated = new EventEmitter<void>();

  editable: any = {};
  loading = false;

  constructor(private service: AdminCourseService) { }

  ngOnInit() {
    this.editable = { ...this.course };
  }

  // ✅ UPDATE
  updateCourse() {
    console.log('updateCourse called with editable:', this.editable);
    this.loading = true;

    this.service.updateCourse(this.editable).subscribe({
      next: () => {
        console.log('Course updated successfully');
        alert('Course Updated ✅');
        this.updated.emit();   // refresh parent
        this.close.emit();     // close dialog
      },
      error: (err) => {
        console.error('Update failed:', err);
        alert('Update failed ❌');
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  // ✅ DELETE (FIXED)
  deleteCourse() {
    if (!confirm('Are you sure you want to delete this course?')) return;

    console.log('deleteCourse called for course id:', this.course.id);
    this.loading = true;

    this.service.deleteCourse(this.course.id).subscribe({
      next: (response) => {
        console.log('Delete response:', response);
        alert('Course Deleted 🗑️');

        // 🔥 IMPORTANT ORDER
        this.updated.emit();   // refresh list
        this.close.emit();     // close dialog
      },
      error: (err) => {
        console.error('Delete error:', err);
        alert('Delete failed ❌');
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  closeDialog() {
    this.close.emit();
  }
}