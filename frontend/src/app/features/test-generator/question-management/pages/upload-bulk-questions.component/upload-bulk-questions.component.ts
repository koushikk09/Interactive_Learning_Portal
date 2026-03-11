import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { QuestionService } from '../../services/question.service';

@Component({
  selector: 'app-bulk-upload',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './upload-bulk-questions.component.html',
})
export class BulkUploadComponent {

  private fb = inject(FormBuilder);
  private questionService = inject(QuestionService);

  form = this.fb.group({
    courseName: this.fb.control('', {
      nonNullable: true,
      validators: [Validators.required]
    }),

    subjectName: this.fb.control('', {
      nonNullable: true,
      validators: [Validators.required]
    }),

    chapterName: this.fb.control('', {
      nonNullable: true,
      validators: [Validators.required]
    }),

    topicName: this.fb.control('', {
      nonNullable: true,
      validators: [Validators.required]
    }),

    difficulty: this.fb.control('MEDIUM', {
      nonNullable: true
    }),

    marks: this.fb.control(1, {
      nonNullable: true
    }),

    persist: this.fb.control(true, {
      nonNullable: true
    }),

    file: this.fb.control<File | null>(null, {
      validators: [Validators.required]
    })
  });

  get selectedFile(): File | null {
    return this.form.controls.file.value;
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;

    if (file && file.type !== 'application/pdf') {
      alert('Only PDF files are allowed');
      return;
    }

    this.form.controls.file.setValue(file);
  }
  teacherId = 123; // Replace with actual teacher ID retrieval logic

  upload() {

  if (this.form.invalid) {
    this.form.markAllAsTouched();
    return;
  }

  const formData = new FormData();

  formData.append('courseName', this.form.value.courseName!);
  formData.append('subjectName', this.form.value.subjectName!);
  formData.append('chapterName', this.form.value.chapterName!);
  formData.append('topicName', this.form.value.topicName!);
  formData.append('teacherId', String(this.teacherId));
  formData.append('difficulty', this.form.value.difficulty!);
  formData.append('marks', String(this.form.value.marks));
  formData.append('persist', String(this.form.value.persist));

  const file = this.form.value.file;

  if (file) {
    formData.append('file', file);
  }

  // DEBUG: verify formdata
  for (const pair of formData.entries()) {
    console.log(pair[0], pair[1]);
  }

  this.questionService.bulkUpload(formData).subscribe({
    next: res => console.log("Upload success", res),
    error: err => console.error("Upload failed", err)
  });
}
}