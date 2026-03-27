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

  // Signals for dropdown data
  courses = signal<any[]>([]);
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);

 difficulties = ['EASY', 'MEDIUM', 'HARD'];

  constructor(
    private fb: FormBuilder,
    private courseService: CourseService,
    private router: Router,
      private customTestsService: CustomTestsService,
  ) {}

  ngOnInit(): void {

    // Reactive form
    this.form = this.fb.group({
      testName: [''],
      examId: [''],
      subjectId: [''],
      topicId: [''],
      chapterId: [''],
      difficulty: ['Medium']
    });

    this.loadCourses();
    this.handleCourseChanges();
    this.handleSubjectChanges();
    this.handleTopicChanges();
  }

  // Load Exams (Courses)
  loadCourses(): void {
    this.courseService.getAllCourses().subscribe({
      next: (data) => {
        console.log(data);
        this.courses.set(data);
      }
    });
  }

  // When Exam changes → load Subjects
  handleCourseChanges(): void {

    this.form.get('examId')?.valueChanges.subscribe(examId => {

      // reset dependent dropdowns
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
        next: (data) => {
          this.subjects.set(data);
        }
      });

    });

  }

  // When Subject changes → load Topics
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
        next: (data) => {
          this.topics.set(data);
        }
      });

    });

  }

  // When Topic changes → load Chapters
  handleTopicChanges(): void {

    this.form.get('topicId')?.valueChanges.subscribe(topicId => {

      this.form.patchValue({
        chapterId: ''
      });

      this.chapters.set([]);

      if (!topicId) return;

      this.courseService.getChaptersByTopic(topicId).subscribe({
        next: (data) => {
          this.chapters.set(data);
        }
      });

    });

  }



  

  // Generate Test
  generateTest(): void {

    if (this.form.invalid) return;

    const payload = {
      testName: this.form.value.testName,
      examId: this.form.value.examId,
      subjectId: this.form.value.subjectId,
      topicId: this.form.value.topicId,
      chapterId: this.form.value.chapterId,
      difficulty: this.form.value.difficulty
    };

    console.log('Custom Test Payload:', payload);

    // navigate or call API
   this.customTestsService.createCustomTest(payload).subscribe({

    next: (response) => {

      console.log('Custom Test Created:', response);

      alert('Test Created Successfully');

      
      const testId=response.testId;
      const url = this.router.serializeUrl(
    this.router.createUrlTree(['/exam/custom-test', testId])
  );

 const examWindow = window.open(url, '_blank');

if (examWindow) {
  examWindow.onload = () => {
    examWindow.focus();
  };
}

    /*  this.router.navigate([
        '/exam/custom-test',
        testId
      ]);*/
    },

    error: (err) => {
      console.error('Error creating test:', err);
      alert('Failed to create test');
    }

  });

  }

}