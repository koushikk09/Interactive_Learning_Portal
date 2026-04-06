import { Component, Input, Output, EventEmitter, OnChanges } from '@angular/core';
import {
  ReactiveFormsModule,
  FormGroup,
  FormBuilder,
  Validators,
  FormArray
} from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-chapter-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './instructor-chapter-dialog.html',
  styleUrls: ['./instructor-chapter-dialog.css']
})
export class ChapterDialogComponent implements OnChanges {

  @Input() isOpen = false;
  @Input() topicId!: number;
  @Input() chapter: any;
  @Input() existingVideo: any[] = [];

  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<any>();

  form: FormGroup;

  constructor(private fb: FormBuilder) {
    this.form = this.fb.group({
      name: ['', Validators.required],
      displayOrder: [1, Validators.required],
      videos: this.fb.array([])
    });
  }

  // ✅ getter
  get videos(): FormArray {
    return this.form.get('videos') as FormArray;
  }

  // ✅ FIX: only run when dialog opens
  ngOnChanges() {
    if (!this.isOpen) return;

    // Chapter patch
    if (this.chapter) {
      this.form.patchValue({
        name: this.chapter.name,
        displayOrder: this.chapter.displayOrder
      });
    } else {
      this.form.reset({
        name: '',
        displayOrder: 1
      });
    }

    // Reset videos
    this.videos.clear();

    // Populate videos
    if (this.existingVideo && this.existingVideo.length) {
      this.existingVideo.forEach(v => {
        this.videos.push(this.createVideoGroup(v));
      });
    } else {
      this.addVideo();
    }
  }

  createVideoGroup(video: any = {}): FormGroup {
    return this.fb.group({
      title: [video.title || ''],
      videoUrl: [video.videoUrl || ''],
      studyMaterialUrl: [video.studyMaterialUrl || '']
    });
  }

  addVideo() {
    this.videos.push(this.createVideoGroup());
  }

  removeVideo(index: number) {
    this.videos.removeAt(index);
  }

  submit() {
    if (this.form.invalid) return;

    this.save.emit({
      chapter: {
        name: this.form.value.name,
        displayOrder: this.form.value.displayOrder,
        topicId: this.topicId
      },
      videos: this.form.value.videos
    });
  }
}