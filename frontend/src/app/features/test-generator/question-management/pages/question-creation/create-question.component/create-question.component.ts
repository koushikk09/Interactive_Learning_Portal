import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormGroup,
  FormArray,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';

@Component({
  standalone: true,
  selector: 'app-create-question',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-question.component.html'
})
export class CreateQuestionComponent {

  private fb = inject(FormBuilder);

  form: FormGroup = this.fb.group({
    courseName: ['', Validators.required],
    subjectName: ['', Validators.required],
    chapterName: ['', Validators.required],
    topicName: ['', Validators.required],

    questionText: ['', Validators.required],
    marks: [1, [Validators.required, Validators.min(1)]],

    difficulty: ['EASY', Validators.required],
    questionType: ['MCQ', Validators.required],

    hint: [''],
    solution: [''],

    options: this.fb.array([]),

    correctAnswer: [null],

    minAnswer: [null],
    maxAnswer: [null]
  });

  courses = signal<any[]>([]);
  allSubjects = signal<any[]>([]);
  subjects = signal<any[]>([]);
  allTopics = signal<any[]>([]);
  topics = signal<any[]>([]);

  constructor() {

    this.initializeOptions();
    this.handleQuestionTypeChanges();

    this.loadMockData();

    this.handleCourseChanges();
    this.handleTopicFiltering();
  }

  /* ---------------- MOCK DATA ---------------- */

  loadMockData() {

    this.courses.set([
      { id: 1, title: 'JEE Mains' },
      { id: 2, title: 'NEET' }
    ]);

    this.allSubjects.set([
      { id: 1, name: 'Physics', courseId: 1 },
      { id: 2, name: 'Chemistry', courseId: 1 },
      { id: 3, name: 'Mathematics', courseId: 1 },

      { id: 4, name: 'Physics', courseId: 2 },
      { id: 5, name: 'Chemistry', courseId: 2 },
      { id: 6, name: 'Biology', courseId: 2 }
    ]);

    this.allTopics.set([
      { id: 1, name: 'Kinematics', subjectName: 'Physics', courseId: 1 },
      { id: 2, name: 'Laws of Motion', subjectName: 'Physics', courseId: 1 },
      { id: 3, name: 'Organic Chemistry', subjectName: 'Chemistry', courseId: 1 },

      { id: 4, name: 'Human Physiology', subjectName: 'Biology', courseId: 2 },
      { id: 5, name: 'Plant Kingdom', subjectName: 'Biology', courseId: 2 },
      { id: 6, name: 'Optics', subjectName: 'Physics', courseId: 2 }
    ]);
  }

  /* ---------------- OPTIONS ---------------- */

  get options(): FormArray<FormGroup> {
    return this.form.get('options') as FormArray<FormGroup>;
  }

  initializeOptions() {
    this.addOption();
  }

  addOption() {

    const group = this.fb.group({
      optionText: ['', Validators.required],
      correct: [false]
    });

    this.options.push(group);
  }

  removeOption(index: number) {
    this.options.removeAt(index);
  }

  /* ---------------- QUESTION TYPE ---------------- */

  handleQuestionTypeChanges() {

    this.form.get('questionType')?.valueChanges.subscribe(type => {

      if (type === 'MCQ' || type === 'MSQ') {

        if (this.options.length === 0) {
          this.initializeOptions();
        }

      } else {
        this.options.clear();
      }

      if (type !== 'BOOLEAN') {
        this.form.patchValue({ correctAnswer: null });
      }

      if (type !== 'NUMERICAL') {
        this.form.patchValue({ minAnswer: null, maxAnswer: null });
      }

    });
  }

  /* ---------------- COURSE FILTER ---------------- */

  handleCourseChanges() {

    this.form.get('courseName')?.valueChanges.subscribe(courseId => {

      this.form.patchValue({ subjectName: '', topicName: '' });

      if (!courseId) {
        this.subjects.set([]);
        return;
      }

      const filtered = this.allSubjects().filter(
        subject => subject.courseId === +courseId
      );

      this.subjects.set(filtered);

    });
  }

  /* ---------------- TOPIC FILTER ---------------- */

  handleTopicFiltering() {

    this.form.get('courseName')?.valueChanges.subscribe(() => {
      this.filterTopics();
    });

    this.form.get('subjectName')?.valueChanges.subscribe(() => {
      this.filterTopics();
    });
  }

  filterTopics() {

    const courseId = +this.form.get('courseName')?.value;
    const subjectName = this.form.get('subjectName')?.value;

    if (!courseId || !subjectName) {
      this.topics.set([]);
      return;
    }

    const filtered = this.allTopics().filter(topic =>
      topic.courseId === courseId &&
      topic.subjectName === subjectName
    );

    this.topics.set(filtered);
  }

  /* ---------------- SUBMIT ---------------- */

  submit() {

    if (this.form.invalid) return;

    const type = this.form.value.questionType;

    let payload: any = {
      courseName: this.form.value.courseName,
      subjectName: this.form.value.subjectName,
      chapterName: this.form.value.chapterName,
      topicName: this.form.value.topicName,
      questionText: this.form.value.questionText,
      marks: this.form.value.marks,
      difficulty: this.form.value.difficulty,
      questionType: type,
      hint: this.form.value.hint,
      solution: this.form.value.solution,
      status: 'ACTIVE'
    };

    if (type === 'MCQ' || type === 'MSQ') {
      payload.options = this.form.value.options;
    }

    if (type === 'BOOLEAN') {
      payload.correctAnswer = this.form.value.correctAnswer;
    }

    if (type === 'NUMERICAL') {
      payload.minAnswer = this.form.value.minAnswer;
      payload.maxAnswer = this.form.value.maxAnswer;
    }

    console.log("Question Payload:", payload);

    alert('Question Created Successfully');

    this.form.reset({
      difficulty: 'EASY',
      questionType: 'MCQ',
      marks: 1
    });

    this.options.clear();
    this.initializeOptions();
  }
}