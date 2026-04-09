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
      'flex h-8 w-8 items-center justify-center rounded-lg border text-[11px] font-semibold transition';

    if (item.active) {
      return `${base} border-slate-900 bg-slate-900 text-white shadow-md`;
    }

    switch (item.status) {
      case 'answered':
        return `${base} border-emerald-400 bg-emerald-100 text-emerald-700`;
      case 'markedReview':
        return `${base} border-violet-400 bg-violet-100 text-violet-700`;
      case 'answeredMarked':
        return `${base} border-sky-500 bg-sky-100 text-sky-700`;
      case 'notAnswered':
        return `${base} border-orange-300 bg-orange-50 text-orange-700`;
      default:
        return `${base} border-slate-200 bg-slate-100 text-slate-500`;
    }
  }
}
