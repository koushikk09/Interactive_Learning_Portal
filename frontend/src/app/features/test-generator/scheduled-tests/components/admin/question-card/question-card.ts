import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import {
  SmeQuestionPreviewView,
  questionSnippet,
} from '../../../models/sme-test.models';

@Component({
  selector: 'app-question-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './question-card.html',
})
export class QuestionCardComponent {
  @Input() question: SmeQuestionPreviewView | null = null;
  @Input() selected = false;
  @Input() mode: 'bank' | 'preview' | 'suggestion' = 'bank';
  @Input() actionLabel = 'Add to test';
  @Input() actionDisabled = false;
  @Output() preview = new EventEmitter<number>();
  @Output() action = new EventEmitter<number>();

  readonly questionSnippet = questionSnippet;

  previewQuestion(): void {
    if (this.question?.questionId) {
      this.preview.emit(this.question.questionId);
    }
  }

  emitAction(): void {
    if (this.question?.questionId) {
      this.action.emit(this.question.questionId);
    }
  }
}

