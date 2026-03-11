import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import {
  FormBuilder,
  FormGroup,
  FormArray,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';

import { ActivatedRoute } from '@angular/router';

import { QuestionService } from '../../../services/question.service';
import { CourseService } from '../../../services/course.service';
import { signal } from '@angular/core';

@Component({
  standalone: true,
  selector: 'app-create-question',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-question.component.html'
})
export class CreateQuestionComponent implements OnInit {

  private fb = inject(FormBuilder);
  private questionService = inject(QuestionService);
  private courseService = inject(CourseService);
  public route = inject(ActivatedRoute);

  isEditMode = false;
  isInitializing = false;
  questionNumber: number | null = null;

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
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);

 
  ngOnInit(): void {

  this.initializeOptions();
  this.handleQuestionTypeChanges();
  this.loadCourses();
  this.handleCourseChanges();
  this.handleSubjectChanges();
  this.handleTopicChanges();

  const questionNumber = this.route.snapshot.paramMap.get('questionNumber');

  if (questionNumber) {

    this.isEditMode = true;
    this.questionNumber = Number(questionNumber);

    this.questionService.getQuestionById(this.questionNumber).subscribe({
      next: (question) => {

        console.log("Question loaded:", question);

        this.populateForm(question);

      },
      error: err => console.error("Error loading question", err)
    });

  }

}
  /* ---------------- OPTION ARRAY ---------------- */

  get options(): FormArray<FormGroup> {
    return this.form.get('options') as FormArray<FormGroup>;
  }

  initializeOptions() {

    const type = this.form.get('questionType')?.value;

    this.options.clear();

    if (type === 'MCQ') {

      for (let i = 0; i < 4; i++) {
        this.addOption();
      }

    } else {

      this.addOption();

    }

  }

  addOption() {

    const type = this.form.get('questionType')?.value;

    if (type === 'MCQ' && this.options.length >= 4) return;

    const group = this.fb.group({
      optionText: ['', Validators.required],
      correct: [false]
    });

    this.options.push(group);

  }

  removeOption(index: number) {
    this.options.removeAt(index);
  }

  /* ---------------- QUESTION TYPE CHANGE ---------------- */

  handleQuestionTypeChanges() {

    this.form.get('questionType')?.valueChanges.subscribe(type => {

      if (type === 'MCQ') {

        this.options.clear();

        for (let i = 0; i < 4; i++) {
          this.addOption();
        }

      }

      else if (type === 'MSQ') {

        if (this.options.length === 0) {
          this.initializeOptions();
        }

      }

      else {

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

  /* ---------------- LOAD COURSES ---------------- */

  loadCourses() {

    this.courseService.getAllCourses().subscribe({
      next: (data) => {
        this.courses.set(data);
      },
      error: (err) => {
        console.error('Error loading courses', err);
      }
    });

  }

  /* ---------------- COURSE CHANGE ---------------- */

  handleCourseChanges() {

    this.form.get('courseName')?.valueChanges.subscribe(courseId => {

      if (this.isEditMode) return;
          if (this.isInitializing) return;


      this.form.patchValue({ subjectName: '' });
      this.subjects.set([]);

      if (!courseId) return;

      this.courseService.getSubjectsByExam(courseId).subscribe({
        next: (data) => {
          this.subjects.set(data);
        }
      });

    });

  }

  /* ---------------- SUBJECT CHANGE ---------------- */

  handleSubjectChanges() {

    this.form.get('subjectName')?.valueChanges.subscribe(subjectId => {

      if (this.isEditMode) return;
          if (this.isInitializing) return;


      this.form.patchValue({ topicName: '' });
      this.topics.set([]);

      if (!subjectId) return;

      this.courseService.getTopicsBySubject(subjectId).subscribe({
        next: (data) => {
          this.topics.set(data);
        }
      });

    });

  }

  /* ---------------- TOPIC CHANGE ---------------- */

  handleTopicChanges() {

    this.form.get('topicName')?.valueChanges.subscribe(topicId => {

      if (this.isEditMode) return;
          if (this.isInitializing) return;


      this.form.patchValue({ chapterName: '' });

      if (!topicId) {
        this.chapters.set([]);
        return;
      }

      this.courseService.getChaptersByTopic(topicId).subscribe({
        next: (data) => {
          this.chapters.set(data);
        }
      });

    });

  }

  /* ---------------- POPULATE FORM (EDIT MODE) ---------------- */

 populateForm(q: any) {

  this.form.patchValue({
    courseName: q.courseId,
    subjectName: q.subjectId,
    topicName: q.topicId,
    chapterName: q.chapterId,
    questionText: q.questionText,
    marks: q.marks,
    difficulty: q.difficulty,
    questionType: q.questionType,
    hint: q.hint,
    solution: q.solution
  }, { emitEvent: false });
  if (q.options) {

    this.options.clear();

    q.options.forEach((opt: any) => {
      this.options.push(
        this.fb.group({
          optionText: [opt.optionText],
          correct: [opt.correct]
        })
      );
    });

  }

}

  /* ---------------- MCQ SINGLE SELECT ---------------- */

  selectMcqCorrect(index: number) {

    const type = this.form.get('questionType')?.value;

    if (type === 'MCQ') {

      this.options.controls.forEach((opt, i) => {
        opt.get('correct')?.setValue(i === index);
      });

    }

  }

  getOptionLabel(index: number): string {
    return String.fromCharCode(65 + index);
  }

  /* ---------------- SUBMIT ---------------- */

  submit() {

    if (this.form.invalid) return;

    const type = this.form.value.questionType;

    const correctCount = this.options.controls.filter(
      o => o.value.correct
    ).length;

    if (type === 'MCQ' && correctCount !== 1) {
      alert("MCQ must have exactly one correct answer");
      return;
    }

    if (type === 'MSQ' && correctCount < 1) {
      alert("MSQ must have at least one correct answer");
      return;
    }

    const course = this.courses().find(c => c.id == this.form.value.courseName);
    const subject = this.subjects().find(s => s.id == this.form.value.subjectName);
    const topic = this.topics().find(t => t.id == this.form.value.topicName);
    const chapter = this.chapters().find(c => c.id == this.form.value.chapterName);

    let payload: any = {

      courseName: course?.name,
      subjectName: subject?.name,
      chapterName: chapter?.name,
      topicName: topic?.name,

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

    /* EDIT MODE */

   if (this.isEditMode && this.questionNumber) {

  this.questionService.updateQuestion(this.questionNumber, payload)
    .subscribe({
      next: () => alert("Question Updated Successfully"),
      error: err => console.error("Update failed", err)
    });

} else {

  this.questionService.createQuestion(payload)
    .subscribe({
      next: () => alert("Question Created Successfully")
    });

}

  }

}