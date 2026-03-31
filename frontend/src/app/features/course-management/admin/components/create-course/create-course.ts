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
    isNoneTeacher: false,
    isActive: 0
  };

  constructor(private service: CourseService, private router: Router) { }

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
    this.data.teachers = [t]; // Only allow one teacher
    this.data.isNoneTeacher = false;
    this.searchTeacher = t.fullName; // Update search input to show selected teacher
    this.filteredTeachers = [];
  }

  selectNoneTeacher() {
    this.data.teachers = [];
    this.data.isNoneTeacher = true;
    this.searchTeacher = '';
    this.filteredTeachers = this.teachers;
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
    this.router.navigate(['/admin/courses']);
  }

  async createCourse() {

    if (!this.data.title?.trim()) return alert('Enter Course Name');
    if (!this.data.description?.trim()) return alert('Enter Description');
    if (!this.data.examId) return alert('Select Exam');
    if (!this.data.courseTypeId) return alert('Select Course Type');
    if (!this.data.teachers?.length && !this.data.isNoneTeacher) return alert('Select Teacher or choose None');
    if (this.data.teachers?.length > 1) {
      alert('Only one teacher can be selected for a course');
      return;
    }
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

      let subjectId: number | null = null;

      // Create subject only for Video Lectures (1) and Worksheets (2), not for Test Series (3)
      if (Number(this.data.courseTypeId) !== 3) {
        let subjectName = this.data.subject.name?.trim();
        if (!subjectName) {
          // Use default based on course type
          const courseType = Number(this.data.courseTypeId);
          subjectName = courseType === 2 ? 'Worksheets' : 'Video Lectures';
        }

        const subjectPayload = {
          name: subjectName,
          description: this.data.subject.description || 'null',
          iconUrl: this.data.subject.iconUrl || 'null'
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
        teacherId: this.data.teachers?.length ? this.data.teachers[0].id : null,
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