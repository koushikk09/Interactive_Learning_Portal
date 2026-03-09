import { CommonModule } from '@angular/common';
import { Component, Input, OnInit } from '@angular/core';

@Component({
  selector: 'app-metric-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './metric-card.html'
})
export class MetricCardComponent implements OnInit {

  @Input() title!: string;
  @Input() value!: string;
  @Input() subtitle?: string;
  @Input() iconName?: string;
  @Input() iconColor: string = 'text-gray-400';

  // We remove feather-icons manual script to prevent runtime errors.

  constructor() { }

  ngOnInit() {

  }
}