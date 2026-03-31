import { Component, Signal, computed, signal, Output, EventEmitter, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { ComboCourseService } from '../../services/combo-course';
import { Course } from '../../models/admin-course';
import { Exam } from '../../models/exam.model';
import { ComboCourseDialogComponent } from '../combo-course-dialog/combo-course-dialog';

@Component({
  selector: 'app-combo-course-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ComboCourseDialogComponent],
  templateUrl: './combo-course-list.html'
})
export class ComboCourseListComponent {

  @Output() close = new EventEmitter<void>();

  // ================= SIGNALS =================
  exams = signal<Exam[]>([]);
  selectedExamId = signal<number | null>(null);

  courses = signal<Course[]>([]);
  loading = signal(false);

  selectedCoursesSet = signal(new Set<number>());
  selectedCourses = computed(() => Array.from(this.selectedCoursesSet()));

  showDialog = signal(false);

  // ✅ Getter/Setter for ngModel
  get examId(): number | null {
    return this.selectedExamId();
  }
  set examId(val: number | null) {
    this.selectedExamId.set(val);
  }

  constructor(private service: ComboCourseService, private router: Router) {
    this.fetchExams();

    // Fetch courses whenever selectedExamId changes
    effect(() => {
      const examId = this.selectedExamId();
      if (examId === null) return;

      this.loading.set(true);
      this.courses.set([]);
      this.selectedCoursesSet.set(new Set());

      this.service.getCoursesByExam(examId).subscribe({
        next: (res: Course[]) => {
          // include all courses even if inactive (admin may want to combo-publish later)
          this.courses.set(res || []);
          this.loading.set(false);
        },
        error: (err) => {
          console.error('Course API Error:', err);
          this.loading.set(false);
        }
      });
    });
  }

  // ================= FETCH EXAMS =================
  fetchExams() {
    this.service.getExams().subscribe({
      next: (res: Exam[]) => {
        this.exams.set(res);

        const defaultExam = res.find(e => e.name.toLowerCase() === 'jee main');
        this.selectedExamId.set(defaultExam ? defaultExam.id : res[0]?.id ?? null);
      },
      error: (err) => console.error('Exam API Error:', err)
    });
  }

  // ================= EXAM CHANGE =================
  onExamChange(value?: string | number) {
    if (value != null) {
      this.selectedExamId.set(Number(value));
    }
  }

  // ================= SELECT COURSE =================
  toggleSelection(courseId: number) {
    const setCopy = new Set(this.selectedCoursesSet());
    if (setCopy.has(courseId)) {
      setCopy.delete(courseId);
    } else {
      setCopy.add(courseId);
    }
    this.selectedCoursesSet.set(setCopy);
  }

  // ================= TRACK BY =================
  trackByCourseId(index: number, course: Course): number {
    return course.id;
  }

  // ================= OPEN/CLOSE DIALOG =================
  openDialog() {
    if (this.selectedCourses().length < 2) {
      alert('Please select at least 2 courses');
      return;
    }
    this.showDialog.set(true);
  }

  closeDialog() {
    this.showDialog.set(false);
  }

  closePage() {
    this.close.emit();
    this.router.navigate(['/admin/courses']);
  }
}