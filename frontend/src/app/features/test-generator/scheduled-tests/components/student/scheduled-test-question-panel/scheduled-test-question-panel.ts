import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { LatexComponent } from '../../../../shared/components/latex.component/latex.component';
import {
  ScheduledTestAttemptQuestion,
  ScheduledTestRunnerOption,
} from '../../../services/scheduled-test-runner.service';

const EMPTY_ATTEMPT_QUESTION: ScheduledTestAttemptQuestion = {
  id: 0,
  question: {
    id: 0,
    subjectId: null,
    subjectName: null,
    questionText: '',
    questionType: '',
    marks: null,
    numericalMin: null,
    numericalMax: null,
    options: [],
    correctOptionId: null,
    correctOptionIds: [],
  },
  selectedOptionId: null,
  selectedOptionIds: [],
  correct: false,
  marksObtained: null,
  maxMarks: null,
};

@Component({
  selector: 'app-scheduled-test-question-panel',
  standalone: true,
  imports: [CommonModule, LatexComponent],
  templateUrl: './scheduled-test-question-panel.html',
  styleUrl: './scheduled-test-question-panel.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ScheduledTestQuestionPanelComponent {
  private readonly apiBaseUrl = 'http://localhost:8080';
  private readonly optionLabels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';

  @Input() question: ScheduledTestAttemptQuestion = EMPTY_ATTEMPT_QUESTION;
  @Input() questionNumber = 1;
  @Input() totalQuestions = 0;
  @Input() subjectLabel = 'Assessment';
  @Input() questionType = 'Question';
  @Input() isMarkedForReview = false;
  @Input() selectedOptionIds: number[] = [];
  @Input() numericalAnswer = '';
  @Input() isFirstQuestion = false;
  @Input() isLastQuestion = false;
  @Input() submitting = false;
  @Input() hasSelection = false;

  @Output() optionSelected = new EventEmitter<number>();
  @Output() numericalAnswerChanged = new EventEmitter<string>();
  @Output() saveAndNext = new EventEmitter<void>();
  @Output() toggleReview = new EventEmitter<void>();
  @Output() markForReviewAndNext = new EventEmitter<void>();
  @Output() clearResponse = new EventEmitter<void>();
  @Output() previousQuestion = new EventEmitter<void>();
  @Output() nextQuestion = new EventEmitter<void>();
  @Output() submitTest = new EventEmitter<void>();

  get maxMarks(): number {
    return this.question.maxMarks ?? this.question.question.marks ?? 1;
  }
 isNumerical(question: ScheduledTestAttemptQuestion): boolean {
  const type = (question.question.questionType ?? '').trim().toUpperCase();
  return type === 'NAT' || type === 'NUMERICAL';
}
  get isMultiSelect(): boolean {
    const type = (this.question.question.questionType ?? '').trim().toUpperCase();
    return type === 'MSQ' || type === 'MULTI_SELECT' || type === 'MULTI_CORRECT';
  }

  get canSelectOptions(): boolean {
    return (this.question.question.options ?? []).length > 0;
  }

  optionLabel(index: number): string {
    return this.optionLabels[index] ?? `${index + 1}`;
  }

  isSelected(optionId: number): boolean {
    return this.selectedOptionIds.includes(optionId);
  }

  onNumericalAnswerInput(event: Event): void {
    const target = event.target as HTMLInputElement | null;
    this.numericalAnswerChanged.emit(target?.value ?? '');
  }

  getOptionClasses(option: ScheduledTestRunnerOption): string {
    const base =
      'flex w-full items-start gap-3 rounded-2xl border px-3.5 py-3 text-left transition sm:px-4';

    if (this.isSelected(option.id)) {
      return `${base} border-sky-500 bg-sky-50 text-sky-800 shadow-sm`;
    }

    return `${base} border-slate-200 bg-white text-slate-700 hover:border-sky-200 hover:bg-sky-50/50`;
  }

  getQuestionText(questionText: string | null | undefined): string {
    if (!questionText) {
      return '';
    }

    return questionText.replace(/!\[image\]\((.*?)\)/gi, '').trim();
  }

  getQuestionImageUrl(questionText: string | null | undefined): string | null {
    if (!questionText) {
      return null;
    }

    const match = questionText.match(/!\[image\]\((.*?)\)/i);
    return this.resolveAssetUrl(match?.[1] ?? null);
  }

  resolveOptionImageUrl(option: ScheduledTestRunnerOption): string | null {
    return this.resolveAssetUrl(option.optionImageUrl);
  }

  private resolveAssetUrl(value: string | null | undefined): string | null {
    if (!value) {
      return null;
    }

    const trimmed = value.trim();
    if (!trimmed) {
      return null;
    }

    if (
      trimmed.startsWith('http://') ||
      trimmed.startsWith('https://') ||
      trimmed.startsWith('data:') ||
      trimmed.startsWith('blob:')
    ) {
      return trimmed;
    }

    if (trimmed.startsWith('/')) {
      return `${this.apiBaseUrl}${trimmed}`;
    }

    return `${this.apiBaseUrl}/${trimmed}`;
  }
}
