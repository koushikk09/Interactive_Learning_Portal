import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CourseService } from '../../../question-management/services/course.service';
import { CustomTestsService } from '../../services/custom-tests-service';

@Component({
  selector: 'app-custom-tests',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './custom-tests.component.html'
})
export class CustomTestsComponent implements OnInit {

  form!: FormGroup;

  courses = signal<any[]>([]);
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);

  constructor(
    private fb: FormBuilder,
    private courseService: CourseService,
    private router: Router,
    private customTestsService: CustomTestsService
  ) {}

  ngOnInit(): void {

    this.form = this.fb.group({
      testName: ['', Validators.required],
      examId: ['', Validators.required],
      subjectId: ['', Validators.required],
      topicId: [''],
      chapterId: ['']
    });

    this.loadCourses();
    this.handleCourseChanges();
    this.handleSubjectChanges();
    this.handleTopicChanges();
  }

  loadCourses(): void {
    this.courseService.getAllCourses().subscribe({
      next: (data) => {
        this.courses.set(data);
        if (!this.form.get('examId')?.value && data.length) {
          this.form.patchValue({ examId: data[0].id });
        }
      }
    });
  }

  handleCourseChanges(): void {
    this.form.get('examId')?.valueChanges.subscribe(examId => {

      this.form.patchValue({
        subjectId: '',
        topicId: '',
        chapterId: ''
      });

      this.subjects.set([]);
      this.topics.set([]);
      this.chapters.set([]);

      if (!examId) return;

      this.courseService.getSubjectsByExam(examId).subscribe({
        next: (data) => this.subjects.set(data)
      });
    });
  }

  handleSubjectChanges(): void {
    this.form.get('subjectId')?.valueChanges.subscribe(subjectId => {

      this.form.patchValue({
        topicId: '',
        chapterId: ''
      });

      this.topics.set([]);
      this.chapters.set([]);

      if (!subjectId) return;

      this.courseService.getTopicsBySubject(subjectId).subscribe({
        next: (data) => this.topics.set(data)
      });
    });
  }

  handleTopicChanges(): void {
    this.form.get('topicId')?.valueChanges.subscribe(topicId => {

      this.form.patchValue({ chapterId: '' });
      this.chapters.set([]);

      if (!topicId) return;

      this.courseService.getChaptersByTopic(topicId).subscribe({
        next: (data) => this.chapters.set(data)
      });
    });
  }

  generateTest(): void {

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      alert('Please enter a test name, exam, and subject before generating the test.');
      return;
    }

    const examId = this.toNullableNumber(this.form.value.examId);
    const subjectId = this.toNullableNumber(this.form.value.subjectId);
    const topicId = this.toNullableNumber(this.form.value.topicId);
    const chapterId = this.toNullableNumber(this.form.value.chapterId);

    const payload = {
      testName: (this.form.value.testName ?? '').trim(),
      examId,
      subjectId,
      topicId,
      chapterId,
      subjectName: this.findOptionName(this.subjects(), subjectId),
      topicName: this.findOptionName(this.topics(), topicId),
      chapterName: this.findOptionName(this.chapters(), chapterId)
    };

    const width = 2000;
    const height = 1200;

    const left = (window.screen.width / 2) - (width / 2);
    const top = (window.screen.height / 2) - (height / 2);

    const features = `
      width=${width},
      height=${height},
      top=${top},
      left=${left},
      menubar=no,
      toolbar=no,
      location=no,
      status=no,
      resizable=yes,
      scrollbars=yes
    `;

    const examWindow = window.open('', 'ExamWindow', features);

    if (!examWindow) {
      alert('Popup blocked! Please allow popups.');
      return;
    }

    this.customTestsService.createCustomTest(payload).subscribe({

      next: (response) => {

        const testId = response.testId;
        console.log('res:', response);

        const url = this.router.serializeUrl(
          this.router.createUrlTree(['/exam/custom-test', testId])
        );

        examWindow.location.href = url;
        examWindow.focus();
      },

      error: (err) => {

        examWindow.close();

        console.error(err);
        alert(
          err?.error?.message ||
          err?.error?.error ||
          err?.message ||
          'Failed to create test'
        );
      }

    });
  }

  private toNullableNumber(value: unknown): number | null {
    if (value === null || value === undefined || value === '') {
      return null;
    }

    const normalizedValue = typeof value === 'string' ? value.trim() : value;
    const parsedValue = Number(normalizedValue);
    return Number.isFinite(parsedValue) && parsedValue > 0 ? parsedValue : null;
  }

  private findOptionName(options: any[], id: number | null): string | null {
    if (!id) {
      return null;
    }

    const selectedOption = options.find(option => this.toNullableNumber(option?.id) === id);
    return selectedOption?.name?.trim() || null;
  }
}
