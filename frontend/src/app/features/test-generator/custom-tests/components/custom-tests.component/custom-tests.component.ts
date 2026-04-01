import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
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
      testName: [''],
      examId: [''],
      subjectId: [''],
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
      next: (data) => this.courses.set(data)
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

  // 🔥 OPEN IN NEW WINDOW (BEST POSSIBLE WAY)
  generateTest(): void {

    if (this.form.invalid) return;

    // 👉 Calculate center position
    const width = 2000;
    const height = 1200;

    const left = (window.screen.width / 2) - (width / 2);
    const top = (window.screen.height / 2) - (height / 2);

    // 👉 Window features (forces popup mode)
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

    // ✅ OPEN EMPTY POPUP FIRST
    const examWindow = window.open('', 'ExamWindow', features);

    if (!examWindow) {
      alert('Popup blocked! Please allow popups.');
      return;
    }

    const payload = {
      testName: this.form.value.testName,
      examId: this.form.value.examId,
      subjectId: this.form.value.subjectId,
      topicId: this.form.value.topicId,
      chapterId: this.form.value.chapterId
    };

    this.customTestsService.createCustomTest(payload).subscribe({

      next: (response) => {

        const testId = response.testId;

        const url = this.router.serializeUrl(
          this.router.createUrlTree(['/exam/custom-test', testId])
        );

        // 👉 Load URL inside popup window
        examWindow.location.href = url;
        examWindow.focus();
      },

      error: (err) => {

        examWindow.close();

        console.error(err);
        alert('Failed to create test');
      }

    });
  }
}