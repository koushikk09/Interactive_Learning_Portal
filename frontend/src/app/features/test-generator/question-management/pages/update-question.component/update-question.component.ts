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

  questionNumber!: number;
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

    /* Decode JWT */

    const token = sessionStorage.getItem("token");

    if (token) {
      const decoded = this.decodeJwt(token);
      const resolvedId = this.resolveTeacherId(decoded);
      if (resolvedId) {
        this.teacherId = resolvedId;
      } else {
        console.error('Teacher ID missing in token payload:', decoded);
      }
    }

    /* Get Question ID */

    this.questionNumber = Number(
      this.route.snapshot.paramMap.get('questionNumber')
    );

    /* Load Question */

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

    this.questionService.getQuestionById(this.questionNumber)
      .subscribe((q: any) => {

        console.log('Loaded question:', q);
        /* patch main fields */

        this.form.patchValue({
          questionText: q.questionText,
          marks: q.marks,
          difficulty: q.difficulty,
          questionType: q.questionType,
          hint: q.hint,
          solution: q.solution
        });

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


        /* load courses */

        this.courseService.getAllCourses().subscribe(courses => {

          this.courses.set(courses);

          //     let course = courses.find(
          //    (c: any) =>{ 
          //      console.log('Comparing course:', c.name, 'with question course:', q.courseName);
          //       return c.name === q.courseName}

          // );
          const course = {
            id: 1,
            name: 'JEE Main',
          }; // Replace with actual course ID if available

          // if (!course) return;
          console.log('Loaded courses:', courses);

          /* patch course */
          this.form.patchValue({ courseName: course.id });
          console.log('Patched course ID:', course.id);

          /* load subjects */

          this.courseService.getSubjectsByExam(course.id)
            .subscribe(subjects => {

              this.subjects.set(subjects);
              console.log('Loaded subjects:', subjects);

              const subject = subjects.find(
                (s: any) => s.name === q.subjectName
              );

              if (!subject) return;
              console.log('Matched subject:', subject);

              /* patch subject */
              this.form.patchValue({ subjectName: subject.id });

              /* load topics */

              this.courseService.getTopicsBySubject(subject.id)
                .subscribe(topics => {

                  this.topics.set(topics);

                  const topic = topics.find(
                    (t: any) =>{ 
                      console.log('Comparing topic:', t.name, 'with question topic:', q.topicName);
                       return  t.name === q.topicName}
                  );

                  if (!topic) return;
                  console.log('Matched topic:', topic);

                  /* patch topic */
                  this.form.patchValue({ topicName: topic.id });

                  /* load chapters */

                  this.courseService.getChaptersByTopic(topic.id)
                    .subscribe(chapters => {

                      this.chapters.set(chapters);

                      const chapter = chapters.find(
                        (c: any) => c.name === q.chapterName
                      );

                      if (!chapter) return;

                      /* patch chapter */
                      this.form.patchValue({
                        chapterName: chapter.id
                      });

                    });

                });

            });

        });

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

    this.courseService.getAllCourses()
      .subscribe(courses => {

        this.courses.set(courses);

        const course = courses.find(
          (c: any) => c.name === q.courseName
        );

        if (!course) return;

        this.form.patchValue({ courseName: course.id });

        this.loadSubjects(course.id, q);

      });

  }

  /* ---------------- SUBJECTS ---------------- */

  loadSubjects(courseId: number, q: any) {

    this.courseService.getSubjectsByExam(courseId)
      .subscribe(subjects => {

        this.subjects.set(subjects);

        const subject = subjects.find(
          (s: any) => s.name === q.subjectName
        );

        if (!subject) return;

        this.form.patchValue({ subjectName: subject.id });

        this.loadTopics(subject.id, q);

      });

  }

  /* ---------------- TOPICS ---------------- */

  loadTopics(subjectId: number, q: any) {

    this.courseService.getTopicsBySubject(subjectId)
      .subscribe(topics => {

        this.topics.set(topics);

        const topic = topics.find(
          (t: any) => t.name === q.topicName
        );

        if (!topic) return;

        this.form.patchValue({ topicName: topic.id });

        this.loadChapters(topic.id, q);

      });

  }

  /* ---------------- CHAPTERS ---------------- */

  loadChapters(topicId: number, q: any) {

    this.courseService.getChaptersByTopic(topicId)
      .subscribe(chapters => {

        this.chapters.set(chapters);

        const chapter = chapters.find(
          (c: any) => c.name === q.chapterName
        );

        if (!chapter) return;

        this.form.patchValue({ chapterName: chapter.id });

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

  private decodeJwt(token: string): any | null {
    try {
      const payload = token.split('.')[1];
      if (!payload) return null;
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64.padEnd(
        Math.ceil(base64.length / 4) * 4,
        '='
      );
      return JSON.parse(atob(padded));
    } catch (err) {
      console.error('Failed to decode JWT', err);
      return null;
    }
  }

  private resolveTeacherId(decoded: any): number | null {
    if (!decoded) return null;
    const candidate =
      decoded.teacherId ??
      decoded.teacherID ??
      decoded.teacher_id ??
      decoded.userId ??
      decoded.id ??
      decoded.sub;
    const id = Number(candidate);
    return Number.isFinite(id) && id > 0 ? id : null;
  }

  /* ---------------- UPDATE QUESTION ---------------- */

  updateQuestion() {

    if (this.form.invalid) return;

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

      teacherId: this.teacherId,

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

    this.questionService.updateQuestion(
      this.questionNumber,
      payload
    ).subscribe({

      next: () => {
        alert("Question Updated Successfully");
      },

      error: (err) => {
        console.error(err);
        alert("Failed to update question");
      }

    });

  }

}
