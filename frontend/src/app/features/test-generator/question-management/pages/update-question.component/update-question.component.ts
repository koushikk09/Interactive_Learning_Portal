import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormGroup,
  FormArray,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { QuestionService } from '../../services/question.service';
import { CourseService } from '../../services/course.service';

@Component({
  standalone: true,
  selector: 'app-update-question',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './update-question.component.html'
})
export class UpdateQuestionComponent implements OnInit {

  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private questionService = inject(QuestionService);
  private courseService = inject(CourseService);
  private router=inject(Router);

  questionId!: number;
  teacherId!: number;

  courses = signal<any[]>([]);
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);

  form: FormGroup = this.fb.group({

    courseName: ['', Validators.required],
    subjectName: ['', Validators.required],
    topicName: ['', Validators.required],
    chapterName: ['', Validators.required],

    questionText: ['', Validators.required],
    marks: [1, Validators.required],
    difficulty: ['EASY'],
    questionType: ['MCQ'],

    hint: [''],
    solution: [''],

    options: this.fb.array([]),

    correctAnswer: [null],
    minAnswer: [null],
    maxAnswer: [null]

  });

  get options(): FormArray {
    return this.form.get('options') as FormArray;
  }

  ngOnInit(): void {

    this.questionId = Number(
      this.route.snapshot.paramMap.get('questionId')
    );

    this.loadQuestion();

  }


  /* ---------------- ADD OPTION ---------------- */

  addOption() {

    const group = this.fb.group({
      optionText: ['', Validators.required],
      correct: [false]
    });

    this.options.push(group);

  }


  /* ---------------- REMOVE OPTION ---------------- */

  removeOption(index: number) {

    this.options.removeAt(index);

  }

  /* ---------------- GET QUESTION ---------------- */

  loadQuestion() {

    this.questionService.getQuestionById(this.questionId)
      .subscribe((q: any) => {

        console.log('Loaded question:', q);

        /* Patch basic fields */
        this.patchQuestionFields(q);

        /* Clear options before adding */
        this.options.clear();

        if (q.options) {
          q.options.forEach((opt: any) => {
            this.options.push(
              this.fb.group({
                optionText: [opt.optionText, Validators.required],
                correct: [opt.correct]
              })
            );
          });
        }

        /* 🔥 CLEAN DEPENDENT DROPDOWN FLOW */
        this.loadCourses(q);

      });

  }
  /* ---------------- PATCH BASIC FIELDS ---------------- */

  patchQuestionFields(q: any) {

    this.form.patchValue({

      questionText: q.questionText,
      marks: q.marks,
      difficulty: q.difficulty,
      questionType: q.questionType,
      hint: q.hint,
      solution: q.solution

    });

    if (q.options) {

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

  /* ---------------- COURSES ---------------- */

  loadCourses(q: any) {
    this.courseService.getAllCourses().subscribe(courses => {

  this.courses.set(courses);

  this.form.patchValue({
    courseName: q.courseId   // ⚠️ storing ID
  });

  this.loadSubjects(q);

});
  }

  /* ---------------- SUBJECTS ---------------- */

  loadSubjects(q: any) {

  this.courseService.getSubjectsByExam(q.courseId)
    .subscribe(subjects => {
      console.log(subjects)
      this.subjects.set(subjects);

      this.form.patchValue({
        subjectName: q.subjectId
      });

      this.loadTopics(q);

    });

}
  /* ---------------- TOPICS ---------------- */

  loadTopics(q: any) {

  this.courseService.getTopicsBySubject(q.subjectId)
    .subscribe(topics => {

      this.topics.set(topics);

      this.form.patchValue({
        topicName: q.topicId
      });

      this.loadChapters(q);

    });

}

  /* ---------------- CHAPTERS ---------------- */

 loadChapters(q: any) {

  this.courseService.getChaptersByTopic(q.topicId)
    .subscribe(chapters => {

      this.chapters.set(chapters);

      this.form.patchValue({
        chapterName: q.chapterId
      });

    });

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




  /* ---------------- UPDATE QUESTION ---------------- */

  updateQuestion() {

    //if (this.form.invalid) return;

    const type = this.form.value.questionType;

    const course = this.courses().find(
      c => c.id == this.form.value.courseName
    );

    const subject = this.subjects().find(
      s => s.id == this.form.value.subjectName
    );

    const topic = this.topics().find(
      t => t.id == this.form.value.topicName
    );

    const chapter = this.chapters().find(
      c => c.id == this.form.value.chapterName
    );

    const payload: any = {



      courseName: course?.name,
      subjectName: subject?.name,
      topicName: topic?.name,
      chapterName: chapter?.name,

      questionText: this.form.value.questionText,
      contentFormat: 'PLAIN',
      marks: this.form.value.marks,
      difficulty: this.form.value.difficulty,
      questionType: type,

      hint: this.form.value.hint,
      solution: this.form.value.solution,
      status: 'ACTIVE'

    };
    console.log("djfhs");

    if (type === 'MCQ' || type === 'MSQ') {
      payload.options = this.form.value.options;
    }

    if (type === 'BOOLEAN') {
      payload.correctAnswer = this.form.value.correctAnswer;
       const answer = this.form.value.correctAnswer;

  payload.options = [
    { optionText: 'True', correct: answer === true },
    { optionText: 'False', correct: answer === false }
  ];
    }

    if (type === 'NUMERICAL') {
      console.log("jdhf");
      payload.numericalMin = this.form.value.minAnswer;
      payload.numericalMax = this.form.value.maxAnswer;
    }

    this.questionService.updateQuestion(
      this.questionId,
      payload
    ).subscribe({

      next: () => {
        alert("Question Updated Successfully");
       this.router.navigate(
  ['/instructor/test-generator/question-management/all-questions'],
  {
    queryParams: {
      subjectId: this.form.value.subjectName,
      topicId: this.form.value.topicName,
      chapterId: this.form.value.chapterName
    }
  }
);

      },

      error: (err) => {
        console.error(err);
        alert("Failed to update question");
      }

    });

  }

}
      






