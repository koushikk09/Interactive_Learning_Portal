import { Component, inject, OnInit, signal } from '@angular/core';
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
import { TeacherSubjectAccessService } from '../../../services/teacher-subject-access.service';
import { forkJoin, of } from 'rxjs';
import { map, switchMap } from 'rxjs/operators';
import { LatexComponent } from '../../../../shared/components/latex.component/latex.component';

@Component({
  standalone: true,
  selector: 'app-create-question',
  imports: [CommonModule, ReactiveFormsModule, LatexComponent],
  templateUrl: './create-question.component.html'
})
export class CreateQuestionComponent implements OnInit {

  private fb = inject(FormBuilder);
  private questionService = inject(QuestionService);
  private courseService = inject(CourseService);
  private teacherSubjectAccess = inject(TeacherSubjectAccessService);
  public route = inject(ActivatedRoute);

  form: FormGroup = this.fb.group({

    courseName: ['', Validators.required],
    subjectName: ['', Validators.required],
    chapterName: ['', Validators.required],
    topicName: ['', Validators.required],

    questionText: ['', Validators.required],
    questionImage: [null],

    marks: [1, [Validators.required, Validators.min(1)]],

    difficulty: ['EASY', Validators.required],
    questionType: ['MCQ', Validators.required],

    hint: [''],
    solution: [''],
    solutionImage: [null],

    options: this.fb.array([]),

    correctAnswer: [null],

    minAnswer: [null],
    maxAnswer: [null]

  });

  courses = signal<any[]>([]);
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);
  assignedSubjectNames = signal<string[]>([]);
  questionPreview: string | null = null;
solutionPreview: string | null = null;
optionPreviews: { [key: number]: string | null } = {};

  ngOnInit(): void {

    this.initializeOptions();
    this.handleQuestionTypeChanges();
    this.loadAssignedSubject();
    this.loadCourses();
    this.handleCourseChanges();
    this.handleSubjectChanges();
    this.handleTopicChanges();

  }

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
      optionText: [''],
      optionImage: [null],
      correct: [false]
    });

    this.options.push(group);

  }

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

 onQuestionImageChange(event: any) {

  const file = event.target.files[0];

  if (file) {

    this.form.patchValue({ questionImage: file });

    this.questionPreview = URL.createObjectURL(file);

  }

}

 onSolutionImageChange(event: any) {

  const file = event.target.files[0];

  if (file) {

    this.form.patchValue({ solutionImage: file });

    this.solutionPreview = URL.createObjectURL(file);

  }

}

 onOptionImageChange(event: any, index: number) {

  const file = event.target.files[0];

  if (file) {

    this.options.at(index).patchValue({
      optionImage: file
    });

    this.optionPreviews[index] = URL.createObjectURL(file);

  }

}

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

  loadCourses() {

    this.courseService.getAllCourses().subscribe({
      next: (data) => {
        this.courses.set(data);
      }
    });

  }

  handleCourseChanges() {

    this.form.get('courseName')?.valueChanges.subscribe(courseId => {

      this.form.patchValue({ subjectName: '' });
      this.subjects.set([]);

      if (!courseId) return;

      this.courseService.getSubjectsByExam(courseId).subscribe({
        next: (data) => {
          const filtered = this.filterSubjectsForTeacher(data);
          this.subjects.set(filtered);
          this.syncAssignedSubjectSelection(filtered);
        }
      });

    });

  }

  handleSubjectChanges() {

    this.form.get('subjectName')?.valueChanges.subscribe(subjectId => {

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

  private loadAssignedSubject(): void {
    this.teacherSubjectAccess.getAssignedSubjectNames().subscribe({
      next: (subjectNames) => {
        this.assignedSubjectNames.set(subjectNames);
        const currentSubjects = this.subjects();
        if (currentSubjects.length) {
          const filtered = this.filterSubjectsForTeacher(currentSubjects);
          this.subjects.set(filtered);
          this.syncAssignedSubjectSelection(filtered);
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

  private syncAssignedSubjectSelection(subjects: any[]): void {
    const assigned = this.assignedSubjectNames();
    if (!assigned.length) {
      return;
    }

    const match = (subjects ?? []).find(subject => assigned.some(name => this.normalizeText(subject?.name) === this.normalizeText(name)));
    if (match) {
      this.form.patchValue({ subjectName: match.id });
      return;
    }

    this.form.patchValue({ subjectName: '' });
  }

  private normalizeText(value: string | null | undefined): string {
    return String(value ?? '').trim().replace(/\s+/g, ' ').toLowerCase();
  }

  handleTopicChanges() {

    this.form.get('topicName')?.valueChanges.subscribe(topicId => {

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

  selectMcqCorrect(index: number) {

    this.options.controls.forEach((opt, i) => {
      opt.get('correct')?.setValue(i === index);
    });

  }

  getOptionLabel(index: number): string {
    return String.fromCharCode(65 + index);
  }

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

    const course = this.courses().find(c => c.id == this.form.value.courseName);
    const subject = this.subjects().find(s => s.id == this.form.value.subjectName);
    if (this.assignedSubjectNames().length && !subject) {
      alert('You can only create questions for your assigned subject.');
      return;
    }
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
    if (type === 'NUMERICAL') {
  payload.numericalMin = this.form.value.minAnswer;
  payload.numericalMax = this.form.value.maxAnswer;
}

    const buildOptionsPayload = (imageUrls?: (string | null)[]) => {
       if (type === 'NUMERICAL') {
         console.log("hello world");
    return [
      {
        numericalMin: this.form.value.minAnswer,
        numericalMax: this.form.value.maxAnswer
      }
    ];
  }

  if (type === 'BOOLEAN') {
  const answer = this.form.value.correctAnswer; // true / false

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

    if (!hasImages) {

      const optionsPayload = buildOptionsPayload();
      if (optionsPayload) {
        payload.options = optionsPayload;
      }
      console.log('Submitting payload without images:', payload);
      this.questionService.createQuestion(payload).subscribe({
        next: () => alert("Question Created Successfully"),
        error: () => alert("Failed to create question")
      });

    } 
    else {
      const questionImage$ = this.uploadImageIfPresent(this.form.value.questionImage);
      const solutionImage$ = this.uploadImageIfPresent(this.form.value.solutionImage);
      const optionImageUploads = this.options.controls.map(opt =>
        this.uploadImageIfPresent(opt.value.optionImage)
      );

      const optionImages$ = optionImageUploads.length
        ? forkJoin(optionImageUploads)
        : of([]);

      forkJoin([questionImage$, solutionImage$, optionImages$])
        .pipe(
          switchMap(([questionImageUrl, solutionImageUrl, optionImageUrls]) => {
            if (questionImageUrl) {
              payload.questionText = `${String(payload.questionText ?? '').trim()}\n\n![image](${questionImageUrl})`;
            }
            if (solutionImageUrl) {
              payload.solution = payload.solution
                ? `${String(payload.solution ?? '').trim()}\n\n![image](${solutionImageUrl})`
                : `![image](${solutionImageUrl})`;
            }

            const optionsPayload = buildOptionsPayload(optionImageUrls as (string | null)[]);
            if (optionsPayload) {
              payload.options = optionsPayload;
            }
           
            return this.questionService.createQuestion(payload);
          })
        )
        .subscribe({
          next: () => alert("Question Created with Images"),
          error: () => alert("Upload Failed")
        });

    }

  }

  private uploadImageIfPresent(file: File | null) {
    if (!file) {
      return of<string | null>(null);
    }
    return this.questionService.uploadImage(file).pipe(
      map(res => res?.imageUrl ?? null)
    );
  }

}
