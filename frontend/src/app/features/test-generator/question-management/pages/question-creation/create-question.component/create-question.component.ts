import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormGroup,
  FormArray,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';

import { QuestionService } from '../../../services/question.service';

@Component({
  standalone: true,
  selector: 'app-create-question',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-question.component.html'
})
export class CreateQuestionComponent {

  private fb = inject(FormBuilder);
  private questionService = inject(QuestionService);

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


    // Option based
    options: this.fb.array([]),

    

    // Boolean
    correctAnswer: [null],

    // Numerical
    minAnswer: [null],
    maxAnswer: [null],
     solutionType: ['TEXT'],
  solutionText: [''],
  solutionFile: [null]
  });

  constructor() {
   
    this.handleQuestionTypeChanges();
  }

  /* ---------------- OPTION ARRAY ---------------- */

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

  /* ---------------- TYPE CHANGE LOGIC ---------------- */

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
onFileSelected(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (file) {
    this.form.patchValue({ solutionFile: file });
  }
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
    if (this.form.value.solutionType === 'TEXT') {
  payload.solutionText = this.form.value.solutionText;
}

if (this.form.value.solutionType === 'FILE') {
  payload.solutionFile = this.form.value.solutionFile;
}

    this.questionService.createQuestion(payload).subscribe({
      next: () => {
        alert('Question Created Successfully');
        this.form.reset({
          difficulty: 'EASY',
          questionType: 'MCQ',
          marks: 1,
          status: 'ACTIVE'
        });
        this.options.clear();
        this.initializeOptions();
      }
    });
  }
}