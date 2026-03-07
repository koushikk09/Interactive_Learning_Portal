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
import { CourseService } from '../../../services/course.service';
import { signal } from '@angular/core';
@Component({
  standalone: true,
  selector: 'app-create-question',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-question.component.html'
})
export class CreateQuestionComponent {

  private fb = inject(FormBuilder);
  private questionService = inject(QuestionService);
  private courseService = inject(CourseService);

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

    // Option based
    options: this.fb.array([]),

    // Boolean
    correctAnswer: [null],

    // Numerical
    minAnswer: [null],
    maxAnswer: [null]
  });
  courses = signal<any[]>([]);
  allSubjects= signal<any[]>([]);
  subjects = signal<any[]>([]);
  allTopics = signal<any[]>([]);
  topics = signal<any[]>([]);
  constructor() {
     this.initializeOptions();
     this.handleQuestionTypeChanges();
     this.loadCourses();
     this.loadAllSubjects();     
     this.handleCourseChanges(); 
     this.loadAllTopics();
     this.handleTopicFiltering();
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


  loadCourses() {
    this.courseService.getAllCourses().subscribe({
      next: (data) => {
        console.log("Courses from backend:", data);
        this.courses.set(data);
      },
      error: (err) => {
        console.error('Error loading courses', err);
      }
    });
  }

  loadAllSubjects() {
    this.courseService.getAllSubjects().subscribe({
    next: (data) => {
      console.log("All subjects:", data);
      this.allSubjects.set(data);
    },
    error: (err) => {
      console.error('Error loading subjects', err);
    }
  });
  }
  
 handleCourseChanges() {
  this.form.get('courseName')?.valueChanges.subscribe(courseId => {

    this.form.patchValue({ subjectName: '' });

    if (!courseId) {
      this.subjects.set([]);
      return;
    }

    const filtered = this.allSubjects().filter(
      subject => subject.courseId === +courseId
    );

    console.log("Filtered subjects:", filtered);

    this.subjects.set(filtered);
  });
}

loadAllTopics() {
  this.courseService.getAllTopics().subscribe({
    next: (data) => {
      console.log("All topics:", data);
      this.allTopics.set(data);
    },
    error: (err) => {
      console.error('Error loading topics', err);
    }
  });
}
selectMcqCorrect(index: number) {
  this.options.controls.forEach((opt, i) => {
    opt.get('correct')?.setValue(i === index);
  });
}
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

  console.log("Filtered topics:", filtered);

  this.topics.set(filtered);
}
  /* ---------------- SUBMIT ---------------- */

  submit() {
    if (this.form.invalid) return;

    const type = this.form.value.questionType;
    const teacherId = 1;
    const status = 'ACTIVE';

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
      status: status,
      solution: this.form.value.solution,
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

    this.questionService.createQuestion(payload).subscribe({
      next: () => {
        alert('Question Created Successfully');
        this.form.reset({
          difficulty: 'EASY',
          questionType: 'MCQ',
          marks: 1,

        });
        this.options.clear();
        this.initializeOptions();
      }
    });
  }
}