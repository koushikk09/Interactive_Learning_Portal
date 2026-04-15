import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { InstructorQuestionView, questionSnippet } from '../../../models/instructor-subject-test.models';
import { LatexComponent } from '../../../../shared/components/latex.component/latex.component';

@Component({
  selector: 'app-instructor-question-bank',
  standalone: true,
  imports: [CommonModule, LatexComponent],
  templateUrl: './instructor-question-bank.html',
  styles: [':host{display:block}'],
})
export class InstructorQuestionBankComponent {
  @Input() loading = false;
  @Input() questions: InstructorQuestionView[] = [];
  @Input() selectedQuestionIds: number[] = [];
  @Output() toggleQuestion = new EventEmitter<InstructorQuestionView>();

  readonly questionSnippet = questionSnippet;

  isSelected(questionId: number): boolean {
    return this.selectedQuestionIds.includes(questionId);
  }

  trackByQuestion(_: number, question: InstructorQuestionView): number {
    return question.questionId;
  }

  getTextWithoutImage(questionText: string): string {
    if (!questionText) return '';
    return questionText.split('![')[0];
  }

  hasImage(questionText: string): boolean {
    return questionText?.includes('![') ?? false;
  }

  getQuestionImageUrl(questionText: string): string | null {
    const match = questionText?.match(/!\[image\]\((.*?)\)/i);
    return this.resolveImageUrl(match?.[1] ?? null);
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

    return `http://localhost:8080/api/files/${trimmed}`;
  }
}
