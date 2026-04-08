import { Component, Input, OnChanges, AfterViewInit, ViewChild } from '@angular/core'
import { BaseChartDirective } from 'ng2-charts'
import { CommonModule } from '@angular/common'
import { ChartConfiguration } from 'chart.js'

@Component({
  selector: 'app-line-chart',
  standalone: true,
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './line-chart.html'
})
export class LineChart {

  @Input() labels: string[] = []
  @Input() data: number[] = []
  @Input() color: string = '#4f46e5'
  @Input() fill: boolean = false
  @ViewChild(BaseChartDirective) chart?: BaseChartDirective
  ngAfterViewInit() {

  // Fix for refresh rendering issue
  setTimeout(() => {
    this.chart?.update()
  }, 0)

}
  chartData: ChartConfiguration<'line'>['data'] = {
    labels: [],
    datasets: []
  }

  chartOptions: ChartConfiguration<'line'>['options'] = {
  responsive: true,
  maintainAspectRatio: false, // MUST BE FALSE
  animation: false, // prevents resize glitch
  plugins: {
    legend: {
      display: false
    }
  }
}

 

ngOnChanges() {

  this.chartData = {
    labels: this.labels,
    datasets: [
      {
        data: this.data,
        label: 'Score',
        tension: 0.4,
        borderWidth: 2,
        borderColor: this.color,
        backgroundColor: this.fill ? `${this.color}1A` : 'transparent', // 1A is ~10% opacity
        fill: this.fill
      }
    ]
  }

  // Force update on data change
  setTimeout(() => {
    this.chart?.update()
  }, 0)

}

}