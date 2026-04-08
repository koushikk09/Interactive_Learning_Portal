import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import * as feather from 'feather-icons';

@Component({
  selector: 'app-revenue-metric-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './revenue-metric-card.html'
})
export class RevenueMetricCardComponent implements OnChanges {
  @Input() title: string = '';
  @Input() value: string | number = '';
  @Input() trend: number = 0;
  @Input() trendType: 'percentage' | 'number' = 'percentage';
  @Input() icon: string = '';
  @Input() iconBgColor: string = 'bg-blue-100';
  @Input() iconColor: string = 'text-blue-600';

  iconSvg: SafeHtml | null = null;
  isPositive: boolean = true;

  constructor(private sanitizer: DomSanitizer) { }

  ngOnChanges(changes: SimpleChanges) {
    if (changes['icon'] && this.icon) {
      this.updateIcon();
    }
    if (changes['trend']) {
      this.isPositive = this.trend >= 0;
    }
  }

  private updateIcon() {
    const icon = feather.icons[this.icon as keyof typeof feather.icons];
    if (icon) {
      const svg = icon.toSvg({
        class: `w-5 h-5 ${this.iconColor}`,
        'stroke-width': '2'
      });
      this.iconSvg = this.sanitizer.bypassSecurityTrustHtml(svg);
    }
  }
}
