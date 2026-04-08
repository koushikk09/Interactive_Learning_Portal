import { Component, input, effect, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';

@Component({
  selector: 'app-donut-chart',
  standalone: true,
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './donut-chart.html'
})
export class DonutChart {

  labels = input<string[]>([]);
  values = input<number[]>([]);
  colors = input<string[]>(['#3b82f6', '#8b5cf6', '#f59e0b', '#22c55e', '#10b981', '#84cc16']);

  chartType: ChartConfiguration<'doughnut'>['type'] = 'doughnut';

  chartData = signal<ChartConfiguration<'doughnut'>['data']>({
    labels: [],
    datasets: []
  });

  chartOptions: ChartConfiguration<'doughnut'>['options'] = {
  responsive: true,
  maintainAspectRatio: false,
  cutout: '65%', // donut shape
  plugins: {
    legend: {
      display: false
    }
  }
}

  constructor() {
    effect(() => {
      this.chartData.set({
        labels: this.labels(),
        datasets: [
          {
            data: this.values(),
            backgroundColor: this.colors(),
            borderWidth: 0
          }
        ]
      });
    });
  }
}