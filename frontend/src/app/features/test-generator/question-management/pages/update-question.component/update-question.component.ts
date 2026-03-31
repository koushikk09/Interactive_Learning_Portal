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
import { forkJoin, of } from 'rxjs';
import { map, switchMap } from 'rxjs/operators';

import { QuestionService } from '../../services/question.service';
import { CourseService } from '../../services/course.service';
import { LatexComponent } from '../../../shared/components/latex.component/latex.component';

@Component({
  standalone: true,
  selector: 'app-update-question',
  imports: [CommonModule, ReactiveFormsModule, LatexComponent],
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
  questionPreview: string | null = null;
  solutionPreview: string | null = null;
  optionPreviews: { [key: number]: string | null } = {};

  form: FormGroup = this.fb.group({

    courseName: ['', Validators.required],
    subjectName: ['', Validators.required],
    topicName: ['', Validators.required],
    chapterName: ['', Validators.required],

    questionText: ['', Validators.required],
    questionImage: [null],
    marks: [1, Validators.required],
    difficulty: ['EASY'],
    questionType: ['MCQ'],

    hint: [''],
    solution: [''],
    solutionImage: [null],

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
      optionImage: [null],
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
        this.optionPreviews = {};

        if (q.options) {
          q.options.forEach((opt: any, index: number) => {
            this.options.push(
              this.fb.group({
                optionText: [opt.optionText, Validators.required],
                optionImage: [null],
                correct: [opt.correct]
              })
            );
            this.optionPreviews[index] = opt.optionImageUrl ?? null;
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

  onQuestionImageChange(event: any) {
    const file = event.target.files?.[0];
    if (file) {
      this.form.patchValue({ questionImage: file });
      this.questionPreview = URL.createObjectURL(file);
    }
  }

  onSolutionImageChange(event: any) {
    const file = event.target.files?.[0];
    if (file) {
      this.form.patchValue({ solutionImage: file });
      this.solutionPreview = URL.createObjectURL(file);
    }
  }

  onOptionImageChange(event: any, index: number) {
    const file = event.target.files?.[0];
    if (file) {
      this.options.at(index).patchValue({ optionImage: file });
      this.optionPreviews[index] = URL.createObjectURL(file);
    }
  }

  uploadImageIfPresent(file: File | null) {
    if (!file) {
      return of<string | null>(null);
    }
    return this.questionService.uploadImage(file).pipe(
      map(res => res?.imageUrl ?? null)
    );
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
      courseId: course?.id ?? Number(this.form.value.courseName),
      subjectId: subject?.id ?? Number(this.form.value.subjectName),
      topicId: topic?.id ?? Number(this.form.value.topicName),
      chapterId: chapter?.id ?? Number(this.form.value.chapterName),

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

    const appendImageToText = (text: string, imageUrl: string) =>
      `${text}\n\n![image](${imageUrl})`;

    const buildOptionsPayload = (imageUrls?: (string | null)[]) => {
      if (type === 'NUMERICAL') {
        return [
          {
            numericalMin: this.form.value.minAnswer,
            numericalMax: this.form.value.maxAnswer
          }
        ];
      }

      if (type === 'BOOLEAN') {
        const answer = this.form.value.correctAnswer;
        return [
          { optionText: 'True', correct: answer === true },
          { optionText: 'False', correct: answer === false }
        ];
      }

      if (type !== 'MCQ' && type !== 'MSQ') {
        return undefined;
      }

      return this.options.controls.map((opt, index) => ({
        optionText: opt.value.optionText,
        correct: opt.value.correct,
        optionImageUrl: imageUrls ? (imageUrls[index] ?? undefined) : undefined
      }));
    };

    const hasImages =
      this.form.value.questionImage ||
      this.form.value.solutionImage ||
      this.options.controls.some(o => o.value.optionImage);

    const saveQuestion = (questionImageUrl: string | null, solutionImageUrl: string | null, optionImageUrls: (string | null)[] = []) => {
      if (questionImageUrl) {
        payload.questionText = appendImageToText(payload.questionText, questionImageUrl);
      }

      if (solutionImageUrl) {
        payload.solution = payload.solution
          ? appendImageToText(payload.solution, solutionImageUrl)
          : appendImageToText('', solutionImageUrl).trim();
      }

      const optionsPayload = buildOptionsPayload(optionImageUrls);
      if (optionsPayload) {
        payload.options = optionsPayload;
      }

      this.questionService.updateQuestion(this.questionId, payload).subscribe({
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
    };

    if (!hasImages) {
      const optionsPayload = buildOptionsPayload();
      if (optionsPayload) {
        payload.options = optionsPayload;
      }
      saveQuestion(null, null, []);
      return;
    }

    const questionImage$ = this.uploadImageIfPresent(this.form.value.questionImage);
    const solutionImage$ = this.uploadImageIfPresent(this.form.value.solutionImage);
    const optionImageUploads = this.options.controls.map(opt =>
      this.uploadImageIfPresent(opt.value.optionImage)
    );

    const optionImages$ = optionImageUploads.length ? forkJoin(optionImageUploads) : of([]);

    forkJoin([questionImage$, solutionImage$, optionImages$])
      .pipe(
        switchMap(([questionImageUrl, solutionImageUrl, optionImageUrls]) => {
          saveQuestion(questionImageUrl, solutionImageUrl, optionImageUrls as (string | null)[]);
          return of(null);
        })
      )
      .subscribe();

  }

}
      






