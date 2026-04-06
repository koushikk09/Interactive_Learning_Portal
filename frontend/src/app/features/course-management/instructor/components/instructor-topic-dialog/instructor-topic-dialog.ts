import { Component, Input, Output, EventEmitter, OnChanges } from '@angular/core';
import { ReactiveFormsModule,FormGroup, FormBuilder, Validators } from '@angular/forms';
import { ConfirmModalComponent } from '../confirm-modal/confirm-modal';
import { Topic } from '../../models/topic.model';

@Component({
  selector: 'app-topic-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, ConfirmModalComponent],
  templateUrl: './instructor-topic-dialog.html'
})
export class TopicDialogComponent implements OnChanges {

  @Input() isOpen = false;
  @Input() subjectId!: number;
  @Input() topic: Topic | null = null;

  @Output() close = new EventEmitter<void>();
  @Output() save = new EventEmitter<Topic>();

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
    if (this.topic) {
      this.form.patchValue(this.topic);
    } else {
      this.form.reset({ displayOrder: 1 });
    }
  }

  submit() {
    if (this.form.invalid) return;

    this.save.emit({
      ...this.form.value,
      subjectId: this.subjectId
    } as Topic);
  }
}