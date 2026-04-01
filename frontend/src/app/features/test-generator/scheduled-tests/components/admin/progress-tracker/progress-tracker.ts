import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import {
  SmeTestSectionProgress,
  SmeTestSubjectProgress,
  percentage,
} from '../../../models/sme-test.models';

@Component({
  selector: 'app-progress-tracker',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './progress-tracker.html',
})
export class ProgressTrackerComponent {
  @Input() subjects: SmeTestSubjectProgress[] = [];
  @Input() title = 'Coverage tracker';
  @Input() subtitle = 'Stay on top of section fill-rates and pattern completion.';
  @Input() compact = false;

  readonly percentage = percentage;

  totals(): { added: number; required: number } {
    return this.subjects.reduce(
      (acc, subject) => {
        subject.sections.forEach(section => {
          acc.added += section.addedCount ?? 0;
          acc.required += section.requiredCount ?? 0;
        });
        return acc;
      },
      { added: 0, required: 0 },
    );
  }

  subjectTotals(subject: SmeTestSubjectProgress): { added: number; required: number } {
    return subject.sections.reduce(
      (acc, section) => {
        acc.added += section.addedCount ?? 0;
        acc.required += section.requiredCount ?? 0;
        return acc;
      },
      { added: 0, required: 0 },
    );
  }

  statusTone(section: SmeTestSectionProgress): string {
    const fill = percentage(section.addedCount, section.requiredCount);
    if (fill >= 100) {
      return 'bg-emerald-500';
    }
    if (fill >= 70) {
      return 'bg-amber-500';
    }
    return 'bg-sky-500';
  }
}

