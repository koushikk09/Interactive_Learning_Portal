import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface ScheduledTestHeaderSubject {
  id: number | null;
  label: string;
  count: number;
}

export type ScheduledTestHeaderSectionId = 'other' | 'nat';

export interface ScheduledTestHeaderSection {
  id: ScheduledTestHeaderSectionId;
  label: string;
  count: number;
  disabled: boolean;
}

@Component({
  selector: 'app-scheduled-test-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './scheduled-test-header.html',
  styleUrl: './scheduled-test-header.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ScheduledTestHeaderComponent {
  @Input() title = '';
  @Input() examCode = '';
  @Input() candidateName = '';
  @Input() remainingTime = '00:00:00';
  @Input() subjects: ScheduledTestHeaderSubject[] = [];
  @Input() activeSubjectId: number | null = null;
  @Input() sections: ScheduledTestHeaderSection[] = [];
  @Input() activeSectionId: ScheduledTestHeaderSectionId | null = null;

  @Output() subjectSelected = new EventEmitter<number | null>();
  @Output() sectionSelected = new EventEmitter<ScheduledTestHeaderSectionId>();

  get brandText(): string {
    return (this.examCode || this.title || 'Assessment').trim();
  }

  get brandMark(): string {
    const initials = this.brandText
      .split(/[\s_/-]+/)
      .filter(Boolean)
      .slice(0, 2)
      .map(token => token.charAt(0).toUpperCase())
      .join('');

    return initials || 'A';
  }

  get candidateInitials(): string {
    const initials = (this.candidateName || '')
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map(token => token.charAt(0).toUpperCase())
      .join('');

    return initials || 'C';
  }

  get subtitle(): string {
    return [this.examCode, 'Scheduled Assessment'].filter(Boolean).join(' - ');
  }

  onSubjectSelect(subjectId: number | null): void {
    this.subjectSelected.emit(subjectId);
  }

  onSectionSelect(sectionId: ScheduledTestHeaderSectionId): void {
    this.sectionSelected.emit(sectionId);
  }
}
