import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { CourseService } from '../../../question-management/services/course.service';
import { PracticeTestsService } from '../../services/practice-tests-service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-practice-tests',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './practice-tests.component.html'
})
export class PracticeTestsComponent implements OnInit {

  form!: FormGroup;

  courses = signal<any[]>([]);
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);

  difficulties = ['EASY', 'MEDIUM', 'HARD'];

  constructor(
    private fb: FormBuilder,
    private courseService: CourseService,
    private practiceTestsService:PracticeTestsService,
    private router:Router,
  ) {}

  ngOnInit(): void {

    this.form = this.fb.group({
      testName: [''],
      examId: [''],
      subjectId: [''],
      topicId: [''],
      chapterId: [''],
      numberOfQuestions: [''],
      questionType: [''],
      difficulty: ['MEDIUM']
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
        next: (data) => {
          this.subjects.set(data);
        }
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
        next: (data) => {
          this.topics.set(data);
        }
      });

    });

  }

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

  generatePracticeTest(): void {

    if (this.form.invalid) return;

    const payload = {
      testName: this.form.value.testName,
      examId: this.form.value.examId,
      subjectId: this.form.value.subjectId,
      topicId: this.form.value.topicId,
      chapterId: this.form.value.chapterId,
      difficulty: this.form.value.difficulty,
      questionCount:this.form.value.numberOfQuestions,
    };

    console.log('Custom Test Payload:', payload);

    // navigate or call API
   this.practiceTestsService.createPracticeTest(payload).subscribe({

    next: (response) => {

      console.log('Custom Test Created:', response);

      alert('Test Created Successfully');
       const testId=response.testId;
     

      this.router.navigate([
        '/exam/practice-test',
        testId
      ]);

    },

    error: (err) => {
      console.error('Error creating test:', err);
      alert(err.message);
    }

  });

  }

}