// import { Component, input, effect, signal } from '@angular/core';
// import { CommonModule } from '@angular/common';
// import { BaseChartDirective } from 'ng2-charts';
// import { ChartConfiguration } from 'chart.js';

// @Component({
//   selector: 'app-donut-chart',
//   standalone: true,
//   imports: [CommonModule, BaseChartDirective],
//   templateUrl: './donut-chart.html'
// })
// export class DonutChart {

//   labels = input<string[]>([]);
//   values = input<number[]>([]);

//   chartType: ChartConfiguration<'doughnut'>['type'] = 'doughnut';

//   chartData = signal<ChartConfiguration<'doughnut'>['data']>({
//     labels: [],
//     datasets: []
//   });

//   chartOptions: ChartConfiguration<'doughnut'>['options'] = {
//     responsive: true,
//     maintainAspectRatio: false,
//     cutout: '70%',
//     plugins: {
//       legend: {
//         position: 'bottom'
//       }
//     }
//   };

//   constructor() {
//     effect(() => {
//       this.chartData.set({
//         labels: this.labels(),
//         datasets: [
//           {
//             data: this.values(),
//             backgroundColor: [
//               '#22c55e',
//               '#f59e0b',
//               '#ef4444',
//               '#6366f1',
//               '#06b6d4'
//             ],
//             borderWidth: 0
//           }
//         ]
//       });
//     });
//   }
// }
