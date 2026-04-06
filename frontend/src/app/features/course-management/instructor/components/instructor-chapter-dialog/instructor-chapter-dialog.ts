import { Component } from '@angular/core';
import { Input, Output, EventEmitter, OnChanges } from '@angular/core';
import { ReactiveFormsModule, FormGroup,FormBuilder, Validators } from '@angular/forms';
import { ConfirmModalComponent } from '../../components/confirm-modal/confirm-modal';

@Component({
  selector: 'app-chapter-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, ConfirmModalComponent],
  templateUrl: './instructor-chapter-dialog.html'
})
export class ChapterDialogComponent implements OnChanges {

  @Input() isOpen = false;
  @Input() topicId!: number;
  @Input() chapter: any;
  @Input() existingVideo: any;
  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<any>();

  form!: FormGroup;

  constructor(private fb: FormBuilder) {
    this.form = this.fb.group({
      name: ['', Validators.required],
      displayOrder: [1, Validators.required],
      videoUrl: [''],
      studyMaterialUrl: ['']
    });
  }
  ngOnChanges() {
    if (this.chapter) {
      this.form.patchValue(this.chapter);
    }
  }

  submit() {
    this.save.emit({
      chapter: {
        name: this.form.value.name,
        displayOrder: this.form.value.displayOrder,
        topicId: this.topicId
      },
      video: {
        title: this.form.value.name,
        videoUrl: this.form.value.videoUrl,
        studymaterialUrl: this.form.value.studyMaterialUrl
      }
    });
  }
}