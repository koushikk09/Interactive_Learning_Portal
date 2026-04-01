import { Component, EventEmitter, Output, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CourseService } from '../../services/create-course';
import { lastValueFrom } from 'rxjs';

@Component({
  selector: 'app-create-course',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-course.html'
})
export class CreateCourseComponent implements OnInit {

  @Output() close = new EventEmitter<void>();

  exams: any[] = [];
  filteredExams: any[] = [];
  subjects: any[] = [];
  teachers: any[] = [];

  searchExam = '';
  showExamDropdown = false;

  data: any = {
    title: '',
    description: '',
    thumbnailUrl: '',
    examId: null,
    courseTypeId: '',
    subjectId: null,
    teacherId: null,
    price: '',
    validityDays: '',
    isActive: 0
  };

  constructor(private service: CourseService, private router: Router) {}

  ngOnInit() {
    this.loadExams();
  }

  // ===================== EXAMS =====================
  loadExams() {
    this.service.getExams().subscribe(res => {
      this.exams = res;
      this.filteredExams = res;
    });
  }

  filterExams() {
    this.filteredExams = this.exams.filter(e =>
      e.name.toLowerCase().includes(this.searchExam.toLowerCase())
    );
  }

  selectExam(e: any) {
    this.data.examId = e.id;
    this.searchExam = e.name;
    this.filteredExams = [];
    this.showExamDropdown = false;

    // 🔥 Reset dependent fields
    this.data.subjectId = null;
    this.data.teacherId = null;
    this.subjects = [];
    this.teachers = [];

    // ✅ Fetch subjects for selected exam
    this.service.getSubjectsByExam(e.id).subscribe(res => {
      this.subjects = res;
    });
  }

  handleSubjectClick() {
  if (!this.data.examId) {
    alert('Please select exam first');
  }
}

handleTeacherClick() {
  if (!this.data.subjectId) {
    alert('Please select subject first');
  }
}

  // ===================== SUBJECT =====================
  onSubjectChange() {
    if (!this.data.subjectId) return;

    // 🔥 Reset teacher when subject changes
    this.data.teacherId = null;
    this.teachers = [];

    // ✅ Fetch teachers based on subject
    this.service.getTeachersBySubject(this.data.subjectId).subscribe(res => {
      this.teachers = res;
    });
  }

  // ===================== ACTIONS =====================
  cancel() {
    this.close.emit();
    this.router.navigate(['/admin/courses']);
  }

  async createCourse() {

    // ✅ VALIDATIONS
    if (!this.data.title?.trim()) return alert('Enter Course Name');
    if (!this.data.description?.trim()) return alert('Enter Description');
    if (!this.data.examId) return alert('Select Exam');
    if (!this.data.courseTypeId) return alert('Select Course Type');
    if (!this.data.subjectId) return alert('Select Subject');

    const price = Number(this.data.price);
    const days = Number(this.data.validityDays);

    if (isNaN(price) || price < 0) return alert('Invalid price');
    if (isNaN(days) || days < 1) return alert('Invalid validity days');

    const token = sessionStorage.getItem('token');
    if (!token) {
      alert('User not authenticated. Please login again.');
      return;
    }

    try {

      const coursePayload: any = {
        title: this.data.title,
        description: this.data.description,
        thumbnailUrl: this.data.thumbnailUrl || null,
        price,
        validityDays: days,
        examId: this.data.examId,
        courseTypeId: Number(this.data.courseTypeId),
        subjectId: this.data.subjectId,
        teacherId: this.data.teacherId || null, // optional
        isActive: 0
      };

      await lastValueFrom(
        this.service.createCourse(coursePayload)
      );

      alert('Course Created (Inactive) ✅');
      this.close.emit();

    } catch (e: any) {
      console.error('FULL ERROR:', e);

      const status = e?.status || 'Unknown';
      const message = e?.message || 'Something went wrong';

      alert('Status: ' + status + ' | Message: ' + message);
    }
  }
}