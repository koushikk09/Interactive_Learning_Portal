import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

@Component({
  selector: 'app-scheduled-test-attempt-summary',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './scheduled-test-attempt-summary.html',
  styleUrl: './scheduled-test-attempt-summary.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ScheduledTestAttemptSummaryComponent {
  @Input() answeredCount = 0;
  @Input() pendingCount = 0;
  @Input() reviewCount = 0;
}
