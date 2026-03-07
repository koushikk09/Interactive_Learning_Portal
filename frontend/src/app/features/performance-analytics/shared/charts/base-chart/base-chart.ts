// import { Component, Input } from '@angular/core';
// import { BaseChartDirective } from 'ng2-charts';

// import {
//   Chart,
//   CategoryScale,
//   LinearScale,
//   BarElement,
//   ArcElement,
//   Tooltip,
//   Legend,
//   ChartOptions,
//   ChartType,
//   BarController,
//   DoughnutController
// } from 'chart.js';

// Chart.register(
//   BarController,
//   DoughnutController,
//   CategoryScale,
//   LinearScale,
//   BarElement,
//   ArcElement,
//   Tooltip,
//   Legend
// );

// @Component({
//   selector: 'app-base-chart',
//   standalone: true,
//   imports: [BaseChartDirective],
//   templateUrl: './base-chart.html'
// })
// export class BaseChart {

//   @Input() type!: ChartType;

//   @Input() labels: string[] = [];

//   @Input() datasets: any[] = [];

//   @Input() options: ChartOptions | undefined;

//   chartOptions: ChartOptions = {

//   responsive: true,
//   maintainAspectRatio: false,

//   plugins: {
//     legend: {
//       position: 'bottom',
//       labels: {
//         boxWidth: 14,
//         padding: 16
//       }
//     }
//   },

//   scales: {

//     x: {
//       grid: {
//         display: false
//       },

//       ticks: {
//         color: '#6b7280'
//       }
//     },

//     y: {
//       beginAtZero: true,

//       ticks: {
//         stepSize: 5,
//         color: '#6b7280'
//       },

//       grid: {
//         color: '#e5e7eb',   // lighter grid lines
//         lineWidth: 1
//       },

//       border: {
//         display: false
//       }
//     }

//   }

// };
// }
