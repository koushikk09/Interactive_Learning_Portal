import { Component, Input, OnChanges } from '@angular/core'
import { CommonModule } from '@angular/common'
import { DomSanitizer, SafeHtml } from '@angular/platform-browser'
import * as feather from 'feather-icons'

@Component({
  selector: 'app-metric-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './metric-card.html'
})
export class MetricCardComponent implements OnChanges {

  @Input() title!: string
  @Input() value!: string
  @Input() subtitle?: string
  @Input() iconName?: string
  @Input() iconColor: string = 'text-gray-500'

  iconSvg: SafeHtml | null = null

  constructor(private sanitizer: DomSanitizer) {}

  ngOnChanges() {

    if (!this.iconName) return

const icon = feather.icons[this.iconName as keyof typeof feather.icons]
    if (!icon) {
      console.warn('Feather icon not found:', this.iconName)
      return
    }

    const svg = icon.toSvg({
      class: `w-6 h-6 ${this.iconColor}`,
      'stroke-width': '2'
    })

    this.iconSvg = this.sanitizer.bypassSecurityTrustHtml(svg)

  }

}