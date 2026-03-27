import { Component, EventEmitter, Output, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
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

  step = 1;

  exams: any[] = [];
  filteredExams: any[] = [];
  teachers: any[] = [];
  filteredTeachers: any[] = [];

  searchExam = '';
  searchTeacher = '';
  showExamDropdown = false;

  data: any = {
    title: '',
    description: '',
    thumbnailUrl: '',
    examId: null,
    courseTypeId: '',
    price: '',
    validityDays: '',
    subject: {
      name: '',
      description: '',
      iconUrl: '',
      displayOrder: 1
    },
    teachers: [],
    isActive: 0
  };

  constructor(private service: CourseService) { }

  ngOnInit() {
    this.service.getExams().subscribe(res => {
      this.exams = res;
      this.filteredExams = res;
    });

    this.service.getTeachers().subscribe(res => {
      this.teachers = res;
      this.filteredTeachers = res;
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
  }

  filterTeachers() {
    this.filteredTeachers = this.teachers.filter(t =>
      t.fullName.toLowerCase().includes(this.searchTeacher.toLowerCase())
    )
  }

  addTeacher(t: any) {
    const exists = this.data.teachers.some((x: any) => x.id === t.id);
    if (!exists) {
      this.data.teachers.push(t);
    }
  }

  removeTeacher(index: number) {
    this.data.teachers.splice(index, 1);
  }

  goBack() {
    if (this.step > 1) this.step--;
    else this.close.emit();
  }

  next() {
    this.step++;
  }

  cancel() {
    this.close.emit();
  }

  async createCourse() {

    if (!this.data.title?.trim()) return alert('Enter Course Name');
    if (!this.data.description?.trim()) return alert('Enter Description');
    if (!this.data.examId) return alert('Select Exam');
    if (!this.data.courseTypeId) return alert('Select Course Type');
    if (!this.data.teachers?.length) return alert('Select Teacher');

    const price = Number(this.data.price);
    const days = Number(this.data.validityDays);

    if (isNaN(price) || price < 0) return alert('Invalid price');
    if (isNaN(days) || days < 1) return alert('Invalid validity days');

    const token = localStorage.getItem('token');
    if (!token) {
      alert('User not authenticated. Please login again.');
      return;
    }

    try {

      let subjectId: number | null = null;

      if (this.data.courseTypeId == 1 || this.data.courseTypeId == 2) {

        if (!this.data.subject.name?.trim()) {
          return alert('Enter Subject Name');
        }

        const subjectPayload = {
          name: this.data.subject.name,
          description: this.data.subject.description || 'null',
          iconUrl: this.data.subject.iconUrl || 'null',
          examId: this.data.examId
        };

        const subject: any = await lastValueFrom(
          this.service.createSubject(this.data.examId, subjectPayload)
        );

        if (!subject || !subject.id) {
          alert('Subject creation failed');
          return;
        }

        subjectId = subject.id;
      }

      const coursePayload: any = {
        title: this.data.title,
        description: this.data.description,
        thumbnailUrl: this.data.thumbnailUrl || null,
        price,
        validityDays: days,
        examId: this.data.examId,
        courseTypeId: Number(this.data.courseTypeId),
        teacherId: this.data.teachers[0].id,
        isActive: 0
      };

      // ✅ add subjectId only when it exists
      if (subjectId !== null) {
        coursePayload.subjectId = subjectId;
      }

      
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