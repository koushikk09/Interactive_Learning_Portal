import { Component, Input, Output, EventEmitter } from '@angular/core';
import { TestModel } from '../../models/test.model';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-test-card',
  imports: [RouterLink],
  templateUrl: './test-card.html',
  styleUrl: './test-card.css',
})
export class TestCard {
  @Input({required:true})
  test!: TestModel

  @Output() view = new EventEmitter<number>();
  @Output() edit = new EventEmitter<number>();

  statusClass(): string {
    if (this.test.status === 'Scheduled') {
      return 'inline-flex items-center rounded-full bg-emerald-50 px-3 py-1 text-xs font-semibold uppercase tracking-[0.18em] text-emerald-700';
    }

    return 'inline-flex items-center rounded-full bg-sky-50 px-3 py-1 text-xs font-semibold uppercase tracking-[0.18em] text-sky-700';
  }

  onViewClick(): void {
    this.view.emit(this.test.id);
  }

  onEditClick(): void {
    this.edit.emit(this.test.id);
  }
}
