import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { CdkDragDrop, DragDropModule, moveItemInArray } from '@angular/cdk/drag-drop';
import {
  SmeQuestionPreviewView,
  SmeTestQuestion,
  formatSectionLabel,
  questionSnippet,
} from '../../../models/sme-test.models';

@Component({
  selector: 'app-selected-questions',
  standalone: true,
  imports: [CommonModule, DragDropModule],
  templateUrl: './selected-questions.html',
})
export class SelectedQuestionsComponent implements OnChanges {
  @Input() questions: SmeTestQuestion[] = [];
  @Input() previewCache: Record<number, SmeQuestionPreviewView | undefined> = {};
  @Input() readOnly = false;
  @Input() busyQuestionIds: number[] = [];
  @Output() remove = new EventEmitter<number>();
  @Output() reorder = new EventEmitter<number[]>();
  @Output() preview = new EventEmitter<number>();

  viewQuestions: SmeTestQuestion[] = [];
  readonly formatSectionLabel = formatSectionLabel;
  readonly questionSnippet = questionSnippet;

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['questions']) {
      this.viewQuestions = [...this.questions];
    }
  }

  onDrop(event: CdkDragDrop<SmeTestQuestion[]>): void {
    if (this.readOnly || event.previousIndex === event.currentIndex) {
      return;
    }

    moveItemInArray(this.viewQuestions, event.previousIndex, event.currentIndex);
    this.reorder.emit(this.viewQuestions.map(question => question.questionId));
  }

  isBusy(questionId: number): boolean {
    return this.busyQuestionIds.includes(questionId);
  }

  previewQuestion(questionId: number): void {
    this.preview.emit(questionId);
  }

  removeQuestion(questionId: number): void {
    this.remove.emit(questionId);
  }

  trackByQuestion(_: number, question: SmeTestQuestion): number {
    return question.questionId;
  }
}

