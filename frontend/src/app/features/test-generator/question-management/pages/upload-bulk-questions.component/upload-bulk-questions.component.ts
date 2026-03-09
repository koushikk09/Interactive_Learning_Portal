import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-bulk-upload',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './upload-bulk-questions.component.html',
})
export class BulkUploadComponent {

  private fb = inject(FormBuilder);
  private http = inject(HttpClient);

  form = this.fb.group({
    courseName: this.fb.control<string>('', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    subjectName: this.fb.control<string>('', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    chapterName: this.fb.control<string>('', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    topicName: this.fb.control<string>('', {
      nonNullable: true,
      validators: [Validators.required]
    }),
    difficulty: this.fb.control<string>('EASY', {
      nonNullable: true,
      validators: [Validators.required]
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
    this.form.controls.file.setValue(file);
  }

  upload(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const formData = new FormData();
    formData.append('courseName', this.form.controls.courseName.value);
    formData.append('subjectName', this.form.controls.subjectName.value);
    formData.append('chapterName', this.form.controls.chapterName.value);
    formData.append('topicName', this.form.controls.topicName.value);
    formData.append('difficulty', this.form.controls.difficulty.value);

    if (this.selectedFile) {
      formData.append('file', this.selectedFile);
    }

    // Replace with your backend URL
    this.http.post('/api/questions/bulk-upload', formData)
      .subscribe({
        next: () => {
          alert('Bulk upload successful');
          this.form.reset({
            courseName: '',
            subjectName: '',
            chapterName: '',
            topicName: '',
            difficulty: 'EASY',
            file: null
          });
        }
      });
  }
}