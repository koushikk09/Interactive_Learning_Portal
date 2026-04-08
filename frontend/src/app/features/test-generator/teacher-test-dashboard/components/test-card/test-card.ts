import { Component, Input } from '@angular/core';
import { TestModel } from '../../models/test.model';

@Component({
  selector: 'app-test-card',
  imports: [],
  templateUrl: './test-card.html',
  styleUrl: './test-card.css',
})
export class TestCard {
  @Input({required:true})
  test!: TestModel

  statusClass(): string {
    if (this.test.status === 'Scheduled') {
      return 'inline-flex items-center rounded-full bg-emerald-50 px-3 py-1 text-xs font-semibold uppercase tracking-[0.18em] text-emerald-700';
    }

    return 'inline-flex items-center rounded-full bg-sky-50 px-3 py-1 text-xs font-semibold uppercase tracking-[0.18em] text-sky-700';
  }
}
