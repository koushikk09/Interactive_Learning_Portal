import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-star-rating',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="flex items-center gap-1">
      @for (star of stars; track star) {
        <button
          type="button"
          (click)="setRating(star)"
          (mouseenter)="hovered = star"
          (mouseleave)="hovered = 0"
          class="transition-transform duration-150 hover:scale-110 focus:outline-none"
          [attr.aria-label]="'Rate ' + star + ' out of 5'"
        >
          <svg
            class="w-8 h-8 transition-colors duration-150"
            [class]="getStarClass(star)"
            viewBox="0 0 24 24"
            fill="currentColor"
          >
            <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
          </svg>
        </button>
      }
      <span class="ml-2 text-sm font-medium text-slate-400">
        {{ labelFor(hovered || value) }}
      </span>
    </div>
  `
})
export class StarRatingComponent {
  @Input() value = 0;
  @Output() valueChange = new EventEmitter<number>();

  stars = [1, 2, 3, 4, 5];
  hovered = 0;

  setRating(star: number): void {
    this.value = star;
    this.valueChange.emit(star);
  }

  getStarClass(star: number): string {
    const active = star <= (this.hovered || this.value);
    return active ? 'text-amber-400' : 'text-slate-600';
  }

  labelFor(n: number): string {
    const labels: Record<number, string> = {
      1: 'Poor',
      2: 'Fair',
      3: 'Good',
      4: 'Very Good',
      5: 'Excellent'
    };
    return labels[n] ?? '';
  }
}