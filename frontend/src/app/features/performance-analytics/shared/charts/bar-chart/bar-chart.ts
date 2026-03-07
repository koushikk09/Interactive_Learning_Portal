// import { Component, Input, OnChanges } from '@angular/core'
// import { CommonModule } from '@angular/common'
// import { BaseChartDirective } from 'ng2-charts'
// import { ChartConfiguration } from 'chart.js'

// @Component({
//   selector: 'app-bar-chart',
//   standalone: true,
//   imports: [CommonModule, BaseChartDirective],
//   templateUrl: './bar-chart.html'
// })
// export class BarChart implements OnChanges {

//   @Input() labels: string[] = []

//   @Input() datasets: any[] = []

//   chartType: ChartConfiguration<'bar'>['type'] = 'bar'

//   chartData: ChartConfiguration<'bar'>['data'] = {
//     labels: [],
//     datasets: []
//   }

//   chartOptions: ChartConfiguration<'bar'>['options'] = {

//     responsive: true,

//     maintainAspectRatio: false,

//     plugins: {
//       legend: {
//         position: 'bottom'
//       }
//     },

//     scales: {

//       x: {
//         grid: {
//           display: false
//         }
//       },

//       y: {
//         beginAtZero: true,
//         grid: {
//           color: '#f1f5f9'
//         }
//       }

//     }

//   }

//   ngOnChanges() {

//     this.chartData = {

//       labels: this.labels,

//       datasets: this.datasets

//     }

//   }

// }
