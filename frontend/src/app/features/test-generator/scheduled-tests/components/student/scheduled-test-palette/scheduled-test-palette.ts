import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

export type ScheduledQuestionStatus =
  | 'notVisited'
  | 'notAnswered'
  | 'answered'
  | 'markedReview'
  | 'answeredMarked';

export interface ScheduledPaletteItem {
  index: number;
  label: string;
  status: ScheduledQuestionStatus;
  active: boolean;
}

export interface ScheduledPaletteGroup {
  subjectId: number | null;
  subjectLabel: string;
  sectionLabel?: string | null;
  active: boolean;
  items: ScheduledPaletteItem[];
}

@Component({
  selector: 'app-scheduled-test-palette',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './scheduled-test-palette.html',
  styleUrl: './scheduled-test-palette.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ScheduledTestPaletteComponent {
  @Input() groups: ScheduledPaletteGroup[] = [];

  @Output() questionSelected = new EventEmitter<number>();

  get items(): ScheduledPaletteItem[] {
    return this.groups.flatMap(group => group.items);
  }

  get totalQuestions(): number {
    return this.items.length;
  }

  get notVisitedCount(): number {
    return this.items.filter(item => item.status === 'notVisited').length;
  }

  get notAnsweredCount(): number {
    return this.items.filter(item => item.status === 'notAnswered').length;
  }

  get answeredCount(): number {
    return this.items.filter(item => item.status === 'answered').length;
  }

  get markedReviewCount(): number {
    return this.items.filter(item => item.status === 'markedReview').length;
  }

  get answeredMarkedCount(): number {
    return this.items.filter(item => item.status === 'answeredMarked').length;
  }

  selectQuestion(index: number): void {
    this.questionSelected.emit(index);
  }

  buttonClasses(item: ScheduledPaletteItem): string {
    const base =
      'flex h-9 w-9 items-center justify-center rounded-sm border text-[0.72rem] font-semibold transition';

    if (item.active) {
      return `${base} border-red-500 bg-red-500 text-white`;
    }

    switch (item.status) {
      case 'answered':
        return `${base} border-emerald-500 bg-emerald-500 text-white`;
      case 'markedReview':
        return `${base} border-violet-500 bg-violet-500 text-white`;
      case 'answeredMarked':
        return `${base} border-violet-600 bg-violet-100 text-violet-700`;
      case 'notAnswered':
        return `${base} border-red-400 bg-red-100 text-red-600`;
      default:
        return `${base} border-slate-200 bg-white text-slate-700`;
    }
  }
}
