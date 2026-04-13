import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { QuestionService } from '../../services/question.service';
import { CourseService } from '../../services/course.service';

@Component({
  selector: 'app-bulk-upload',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './upload-bulk-questions.component.html',
})
export class BulkUploadComponent implements OnInit {

  private fb = inject(FormBuilder);
  private questionService = inject(QuestionService);
  private courseService = inject(CourseService);

  courses = signal<any[]>([]);
  subjects = signal<any[]>([]);
  topics = signal<any[]>([]);
  chapters = signal<any[]>([]);

  form = this.fb.group({
    courseName: ['', Validators.required],
    subjectName: ['', Validators.required],
    chapterName: ['', Validators.required],
    topicName: ['', Validators.required],
    questionType: ['MCQ', Validators.required],
    difficulty: ['MEDIUM'],
    marks: [1],
    persist: [true],
    file: [null as File | null, Validators.required]
  });

  ngOnInit(): void {
    this.loadCourses();
    this.handleCourseChanges();
    this.handleSubjectChanges();
    this.handleTopicChanges();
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

  handleCourseChanges() {

  this.form.get('courseName')?.valueChanges.subscribe(courseId => {

    this.form.patchValue({ subjectName: '' });
    this.subjects.set([]);

    if (!courseId) return;

    const id = Number(courseId);   // ⭐ convert to number

    this.courseService.getSubjectsByExam(id).subscribe({
      next: (data) => {
        this.subjects.set(data);
      }
    });

  });

}
  handleSubjectChanges() {

  this.form.get('subjectName')?.valueChanges.subscribe(subjectId => {

    this.form.patchValue({ topicName: '' });
    this.topics.set([]);

    if (!subjectId) return;

    const id = Number(subjectId);   // convert string → number

    this.courseService.getTopicsBySubject(id).subscribe({
      next: (data) => {
        this.topics.set(data);
      }
    });

  });

}

   

   handleTopicChanges() {

  this.form.get('topicName')?.valueChanges.subscribe(topicId => {

    this.form.patchValue({ chapterName: '' });

    if (!topicId) {
      this.chapters.set([]);
      return;
    }

    const id = Number(topicId);   // convert string → number

    this.courseService.getChaptersByTopic(id).subscribe({
      next: (data) => {
        this.chapters.set(data);
      }
    });

  });

}

  

  /* ---------------- FILE SELECT ---------------- */

  onFileSelected(event: Event) {

    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;

    if (file && file.type !== 'application/pdf') {
      alert("Only PDF allowed");
      return;
    }

    this.form.controls.file.setValue(file);
  }

  get selectedFile() {
    return this.form.controls.file.value;
  }

  /* ---------------- SUBMIT ---------------- */

  upload() {

    if (this.form.invalid) return;

    const course = this.courses().find(c => c.id == this.form.value.courseName);
    const subject = this.subjects().find(s => s.id == this.form.value.subjectName);
    const topic = this.topics().find(t => t.id == this.form.value.topicName);
    const chapter = this.chapters().find(c => c.id == this.form.value.chapterName);
    const formData = new FormData();

    formData.append('courseId', String(course?.id ?? this.form.value.courseName ?? ''));
    formData.append('courseName', course?.name || '');
    formData.append('subjectName', subject?.name || '');
    formData.append('topicName', topic?.name || '');
    formData.append('chapterName', chapter?.name || '');
    formData.append('questionType', String(this.form.value.questionType ?? 'MCQ'));

    formData.append('difficulty', this.form.value.difficulty!);
    formData.append('marks', String(this.form.value.marks));
    formData.append('persist', String(this.form.value.persist));

    const file = this.form.value.file;

    if (file) {
      formData.append('file', file);
    }

    this.questionService.bulkUpload(formData).subscribe({
      next: res => {
        alert(res.message || "Upload successful");
      },
      error: err => {
        console.error("Upload error", err);
        alert(
          err?.error?.message ||
          err?.error?.error ||
          err?.message ||
          'PDF upload failed'
        );
      }
    });

  }

}
