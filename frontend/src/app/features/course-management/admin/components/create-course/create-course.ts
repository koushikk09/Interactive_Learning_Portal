import { Component, EventEmitter, Output, Input, OnInit, HostListener } from '@angular/core';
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

 @Input() exams: any[] = [];
  filteredExams: any[] = [];
  subjects: any[] = [];
  teachers: any[] = [];
  errors: string[] = [];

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

  fieldErrors: any = {};

  constructor(private service: CourseService, private router: Router) { }

  ngOnInit() {
    this.loadExams();
  }

  // ===================== CLOSE DROPDOWN =====================
  @HostListener('document:click')
  closeDropdown() {
    this.showExamDropdown = false;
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

    // reset
    this.data.subjectId = null;
    this.data.teacherId = null;
    this.subjects = [];
    this.teachers = [];

    this.service.getSubjectsByExam(e.id).subscribe(res => {
      this.subjects = [
        { id: null, name: 'All Subjects' },
        ...res
      ];
    });

    this.validateField('examId');
  }

  handleSubjectClick() {
    if (!this.data.examId) {
      alert('Please select exam first');
    }
  }

 handleTeacherClick() {
  if (this.data.subjectId === undefined || this.data.subjectId === null) {
    alert('Please select subject first');
  }
}

  // ===================== SUBJECT =====================
  onSubjectChange() {

    if (this.data.subjectId === null) {
      this.teachers = [{ id: null, fullName: 'None' }];
      this.data.teacherId = null;
      return;
    }

    if (!this.data.subjectId) return;

    this.data.teacherId = null;
    this.teachers = [];

    this.service.getTeachersBySubject(this.data.subjectId).subscribe(res => {
      this.teachers = res;
    });
  }

  allowOnlyNumbers(event: KeyboardEvent) {
    const charCode = event.which ? event.which : event.keyCode;


    if (
      charCode === 8 ||   // backspace
      charCode === 46 ||  // delete
      charCode === 37 ||  // left arrow
      charCode === 39     // right arrow
    ) {
      return;
    }

    // Allow only numbers (0–9)
    if (charCode < 48 || charCode > 57) {
      event.preventDefault();
    }
  }

  validateField(field: string) {
    switch (field) {
      case 'title':
        this.fieldErrors.title =
          this.data.title?.trim() ? '' : 'Course name is required';
        break;

      case 'description':
        this.fieldErrors.description =
          this.data.description?.trim() ? '' : 'Description is required';
        break;

      case 'examId':
        this.fieldErrors.examId =
          this.data.examId ? '' : 'Please select exam';
        break;

      case 'courseTypeId':
        this.fieldErrors.courseTypeId =
          this.data.courseTypeId ? '' : 'Please select course type';
        break;

      case 'subjectId':
        this.fieldErrors.subjectId =
          (this.data.subjectId !== undefined)
            ? ''
            : 'Please select subject';
        break;

      case 'price':
        const price = Number(this.data.price);
        this.fieldErrors.price =
          (!this.data.price || isNaN(price) || price <= 0)
            ? 'Enter valid price (numbers only)'
            : '';
        break;

      case 'validityDays':
        const days = Number(this.data.validityDays);
        this.fieldErrors.validityDays =
          (!this.data.validityDays || isNaN(days) || days <= 0)
            ? 'Enter valid days (numbers only)'
            : '';
        break;
    }
  }

  isFormValid(): boolean {
    return (
      !Object.values(this.fieldErrors).some(e => e) &&
      this.data.title &&
      this.data.description &&
      this.data.examId &&
      this.data.courseTypeId &&
      this.data.subjectId !== undefined &&
      this.data.price &&
      this.data.validityDays
    );
  }

  // ===================== ACTION =====================
  isLoading = false;

  async createCourse() {
    this.errors = [];

    // validate all fields first
    Object.keys(this.data).forEach(field => this.validateField(field));

    if (!this.isFormValid()) {
      this.errors.push('Please fix validation errors before submitting.');
      return;
    }

    this.isLoading = true;

    try {
      const payload = {
        title: this.data.title,
        description: this.data.description,
        thumbnailUrl: this.data.thumbnailUrl || null,
        price: Number(this.data.price),
        validityDays: Number(this.data.validityDays),
        examId: this.data.examId,
        courseTypeId: Number(this.data.courseTypeId),
        subjectId: this.data.subjectId,
        teacherId: this.data.teacherId,
        isActive: 0
      };

      console.log('PAYLOAD:', payload); // 🔍 debug

      await lastValueFrom(this.service.createCourse(payload));

      alert('✅ Course created successfully!');
      this.close.emit();

    } catch (e: any) {
      console.error('CREATE COURSE ERROR:', e);

      // 🔥 Extract backend error if available
      if (e?.error?.message) {
        this.errors.push(e.error.message);
      } else if (e?.status === 500) {
        this.errors.push('Server error (500). Please check backend logs.');
      } else {
        this.errors.push('Something went wrong. Please try again.');
      }

    } finally {
      this.isLoading = false;
    }
  }

  cancel() {
    this.close.emit();
    this.router.navigate(['/admin/courses']);
  }
}