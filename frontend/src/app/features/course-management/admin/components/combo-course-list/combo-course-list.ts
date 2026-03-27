import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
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
export class ComboCourseListComponent implements OnInit {

  @Output() close = new EventEmitter<void>();

  exams: Exam[] = [];
  selectedExamId: number | null = null;

  courses: Course[] = [];
  selectedCourses: number[] = [];
  showDialog = false;

  constructor(private service: ComboCourseService) {}

  ngOnInit(): void {
    this.service.getExams().subscribe((res: Exam[]) => {
      this.exams = res;

      // Default exam: JEE Main
      const defaultExam = this.exams.find(e => e.name.toLowerCase() === 'jee main');
      this.selectedExamId = defaultExam ? defaultExam.id : this.exams[0]?.id || null;

      if (this.selectedExamId) this.loadCourses(this.selectedExamId);
    });
  }

  loadCourses(examId: number) {
    this.selectedCourses = [];
    this.service.getCoursesByExam(examId).subscribe((res: Course[]) => {
      this.courses = res.filter((c: Course) => c.isActive && c.courseTypeId !== 4);
    });
  }

  onExamChange() {
    if (this.selectedExamId) this.loadCourses(this.selectedExamId);
  }

  toggleSelection(courseId: number) {
    if (this.selectedCourses.includes(courseId)) {
      this.selectedCourses = this.selectedCourses.filter(c => c !== courseId);
    } else {
      this.selectedCourses.push(courseId);
    }
  }

  openDialog() {
    if (this.selectedCourses.length >= 2) this.showDialog = true;
  }

  closeDialog() {
    this.showDialog = false;
  }
}