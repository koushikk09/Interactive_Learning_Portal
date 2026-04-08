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
import { TeacherSubjectAccessService } from '../../services/teacher-subject-access.service';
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
  private teacherSubjectAccess = inject(TeacherSubjectAccessService);
  private router=inject(Router);

  questionId!: number;
  teacherId!: number;

  courses = signal<any[]>([]);
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);
  assignedSubjectNames = signal<string[]>([]);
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

    this.loadAssignedSubject();
    this.loadQuestion();

  }


  /* ---------------- ADD OPTION ---------------- */

  addOption() {

    const group = this.fb.group({
      optionText: [''],
      optionImage: [null],
      correct: [false]
    });

    this.options.push(group);

  }


  /* ---------------- REMOVE OPTION ---------------- */

  removeOption(index: number) {

    this.options.removeAt(index);

  }

  private extractImageUrlFromText(text: string | null | undefined): string | null {
    if (!text) {
      return null;
    }

    const markdownMatch = text.match(/!\[image\]\((.*?)\)/i);
    if (markdownMatch?.[1]) {
      return markdownMatch[1];
    }

    const bareUrlMatch = text.match(/(\/api\/files\/[^\s)]+|https?:\/\/[^\s)]+|data:[^\s)]+|blob:[^\s)]+)/i);
    return bareUrlMatch?.[1] ?? null;
  }

  getPreviewText(text: string | null | undefined): string {
    if (!text) {
      return '';
    }

    return text.replace(/!\[image\]\((.*?)\)/gi, '').trim();
  }

  resolveImageUrl(url: string | null | undefined): string | null {
    if (!url) {
      return null;
    }

    const trimmed = url.trim();
    if (
      trimmed.startsWith('http://') ||
      trimmed.startsWith('https://') ||
      trimmed.startsWith('data:') ||
      trimmed.startsWith('blob:')
    ) {
      return trimmed;
    }

    if (trimmed.startsWith('/')) {
      return `http://localhost:8080${trimmed}`;
    }

    return `http://localhost:8080/${trimmed}`;
  }

  /* ---------------- GET QUESTION ---------------- */

  loadQuestion() {
    this.questionService.getQuestionById(this.questionId)
      .pipe(
        switchMap((q: any) =>
          forkJoin({
            courses: this.courseService.getAllCourses(),
            subjects: this.courseService.getSubjectsByExam(q.courseId),
            topics: this.courseService.getTopicsBySubject(q.subjectId),
            chapters: this.courseService.getChaptersByTopic(q.topicId)
          }).pipe(
            map((lookups: { courses: any[]; subjects: any[]; topics: any[]; chapters: any[] }) => ({
              q,
              ...lookups
            }))
          )
        )
      )
      .subscribe({
        next: ({ q, courses, subjects, topics, chapters }) => {
          this.courses.set(courses);
          const filteredSubjects = this.filterSubjectsForTeacher(subjects);
          this.subjects.set(filteredSubjects);
          this.topics.set(topics);
          this.chapters.set(chapters);

          this.patchQuestionFields(q);
          this.questionPreview = this.extractImageUrlFromText(q.questionText);
          this.solutionPreview = this.extractImageUrlFromText(q.solution);

          this.form.patchValue({
            courseName: q.courseId,
            subjectName: q.subjectId,
            topicName: q.topicId,
            chapterName: q.chapterId
          });

          this.syncAssignedSubjectSelection(filteredSubjects, q.subjectId);

          this.options.clear();
          this.optionPreviews = {};

          if (q.options) {
            q.options.forEach((opt: any, index: number) => {
              this.options.push(
                this.fb.group({
                  optionText: [opt.optionText ?? ''],
                  optionImage: [null],
                  correct: [opt.correct]
                })
              );
              this.optionPreviews[index] = opt.optionImageUrl ?? null;
            });
          }
        },
        error: (err) => {
          console.error('Failed to load question details', err);
        }
      });

  }

  private loadAssignedSubject(): void {
    this.teacherSubjectAccess.getAssignedSubjectNames().subscribe({
      next: (subjectNames) => {
        this.assignedSubjectNames.set(subjectNames);
        if (this.subjects().length) {
          const filtered = this.filterSubjectsForTeacher(this.subjects());
          this.subjects.set(filtered);
          this.syncAssignedSubjectSelection(filtered, this.form.value.subjectName);
        }
      },
      error: () => {
        this.assignedSubjectNames.set([]);
      }
    });
  }

  private filterSubjectsForTeacher(subjects: any[]): any[] {
    const assigned = this.assignedSubjectNames();
    if (!assigned.length) {
      return subjects;
    }

    const normalizedAssigned = assigned.map(subject => this.normalizeText(subject));
    return (subjects ?? []).filter(subject => normalizedAssigned.includes(this.normalizeText(subject?.name)));
  }

  private syncAssignedSubjectSelection(subjects: any[], currentSubjectId?: number | string | null): void {
    const assigned = this.assignedSubjectNames();
    if (!assigned.length) {
      return;
    }

    const match = (subjects ?? []).find(subject => assigned.some(name => this.normalizeText(subject?.name) === this.normalizeText(name)));
    if (match) {
      this.form.patchValue({ subjectName: match.id });
      return;
    }

    if (currentSubjectId != null && String(currentSubjectId) !== '') {
      this.form.patchValue({ subjectName: '' });
    }
  }

  private normalizeText(value: string | null | undefined): string {
    return String(value ?? '').trim().replace(/\s+/g, ' ').toLowerCase();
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
    if (this.assignedSubjectNames().length && !subject) {
      alert('You can only update questions for your assigned subject.');
      return;
    }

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
        optionText: String(opt.value.optionText ?? '').trim(),
        correct: opt.value.correct,
        optionImageUrl: imageUrls ? (imageUrls[index] ?? undefined) : undefined
      }));
    };

    if ((type === 'MCQ' || type === 'MSQ') && !this.options.controls.every((opt, index) => {
      const optionText = String(opt.value.optionText ?? '').trim();
      return Boolean(optionText || opt.value.optionImage || this.optionPreviews[index]);
    })) {
      alert('Each option needs either text or an image.');
      return;
    }

    const hasImages =
      this.form.value.questionImage ||
      this.form.value.solutionImage ||
      this.options.controls.some(o => o.value.optionImage);

    const saveQuestion = (questionImageUrl: string | null, solutionImageUrl: string | null, optionImageUrls: (string | null)[] = []) => {
      if (questionImageUrl) {
        payload.questionText = `${String(payload.questionText ?? '').trim()}\n\n![image](${questionImageUrl})`;
      }

      if (solutionImageUrl) {
        payload.solution = payload.solution
          ? `${String(payload.solution ?? '').trim()}\n\n![image](${solutionImageUrl})`
          : `![image](${solutionImageUrl})`;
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
      






