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
      questionTypes: [[] as string[]],
      difficulties: [[] as string[]]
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
        chapterId: '',
        numberOfQuestions: ''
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

  toggleQuestionType(questionType: string): void {
    const current = (this.form.value.questionTypes as string[] | null) ?? [];
    const next = current.includes(questionType)
      ? current.filter(type => type !== questionType)
      : [...current, questionType];
    this.form.patchValue({ questionTypes: next });
  }

  isQuestionTypeSelected(questionType: string): boolean {
    const current = (this.form.value.questionTypes as string[] | null) ?? [];
    return current.includes(questionType);
  }

  toggleDifficulty(difficulty: string): void {
    const current = (this.form.value.difficulties as string[] | null) ?? [];
    const next = current.includes(difficulty)
      ? current.filter(value => value !== difficulty)
      : [...current, difficulty];
    this.form.patchValue({ difficulties: next });
  }

  isDifficultySelected(difficulty: string): boolean {
    const current = (this.form.value.difficulties as string[] | null) ?? [];
    return current.includes(difficulty);
  }

  generatePracticeTest(): void {

    if (this.form.invalid) return;

    const selectedQuestionTypes = ((this.form.value.questionTypes ?? []) as unknown[])
      .filter((type): type is string => typeof type === 'string' && type.trim().length > 0)
      .map(type => type.trim().toUpperCase());

    const selectedDifficulties = ((this.form.value.difficulties ?? []) as unknown[])
      .filter((difficulty): difficulty is string => typeof difficulty === 'string' && difficulty.trim().length > 0)
      .map(difficulty => difficulty.trim().toUpperCase());

    const payload = {
      testName: this.form.value.testName,
      examId: this.form.value.examId,
      subjectId: this.form.value.subjectId,
      topicId: this.form.value.topicId,
      chapterId: this.form.value.chapterId,
      difficulties: selectedDifficulties.length ? selectedDifficulties : null,
      questionTypes: selectedQuestionTypes.length ? selectedQuestionTypes : null,
      questionCount: this.form.value.numberOfQuestions ? Number(this.form.value.numberOfQuestions) : null,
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
