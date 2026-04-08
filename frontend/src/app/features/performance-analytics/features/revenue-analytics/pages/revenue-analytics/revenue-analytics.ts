import { Component, ElementRef, OnInit, ViewChild, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RevenueAnalyticsSignalStore } from '../../../../store/revenue-analytics.signal-store';
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { LineChart } from '../../../../shared/charts/line-chart/line-chart';
import { DonutChart } from '../../../../shared/charts/donut-chart/donut-chart';
import { RevenueMetricCardComponent } from '../../components/revenue-metric-card/revenue-metric-card';
import * as feather from 'feather-icons';
// @ts-ignore
import html2canvas from 'html2canvas';
// @ts-ignore
import { jsPDF } from 'jspdf';
import * as XLSX from 'xlsx';

@Component({
  selector: 'app-revenue-analytics',
  standalone: true,
  imports: [
    CommonModule,
    AnalyticsChartCard,
    LineChart,
    DonutChart,
    RevenueMetricCardComponent
  ],
  providers: [RevenueAnalyticsSignalStore],
  templateUrl: './revenue-analytics.html'
})
export class RevenueAnalytics implements OnInit {
  @ViewChild('exportContainer', { static: false }) exportContainer!: ElementRef;

  constructor(public store: RevenueAnalyticsSignalStore) {
    effect(() => {
      // Re-run feather icon replacement whenever data loads
      if (!this.store.loading() && this.store.metrics()) {
        setTimeout(() => feather.replace(), 0);
      }
    });
  }

  ngOnInit() {
    this.store.loadData();
  }

  ngAfterViewInit() {
    feather.replace();
  }

  async exportReport() {
    if (!this.exportContainer) return;

    // 1. Download PDF using html2canvas and jspdf
    const element = this.exportContainer.nativeElement;

    // Save original styles that might affect rendering
    const originalStyles = {
      overflow: element.style.overflow,
      height: element.style.height
    };

    // Temporarily adjust styles for full capture
    element.style.overflow = 'visible';
    element.style.height = 'auto';

    try {
      const canvas = await html2canvas(element, {
        scale: 2,
        useCORS: true,
        logging: false
      });

      const imgData = canvas.toDataURL('image/png');
      const pdf = new jsPDF('p', 'mm', 'a4');

      const pdfWidth = pdf.internal.pageSize.getWidth();
      const pdfHeight = (canvas.height * pdfWidth) / canvas.width;

      pdf.addImage(imgData, 'PNG', 0, 0, pdfWidth, pdfHeight);
      pdf.save('Revenue_Analytics_Report.pdf');

      // 2. Download Excel Document using xlsx
      this.exportExcel();

    } catch (err) {
      console.error('Failed to export PDF', err);
    } finally {
      // Restore styles
      element.style.overflow = originalStyles.overflow;
      element.style.height = originalStyles.height;
    }
  }

  private exportExcel() {
    const wb = XLSX.utils.book_new();

    // 1. Metrics Sheet
    const metricsRaw = this.store.metrics();
    if (metricsRaw) {
      const metricsData = [
        { Metric: 'MRR', Value: metricsRaw.mrr.value, Trend: metricsRaw.mrr.trend + '%' },
        { Metric: 'Active Subs', Value: metricsRaw.activeSubscriptions.value, Trend: metricsRaw.activeSubscriptions.trend },
        { Metric: 'ARR', Value: metricsRaw.arr.value, Trend: metricsRaw.arr.trend + '%' },
        { Metric: 'Enrollment Rate', Value: metricsRaw.enrollmentRate.value + '%', Trend: metricsRaw.enrollmentRate.trend + '%' }
      ];
      const wsMetrics = XLSX.utils.json_to_sheet(metricsData);
      XLSX.utils.book_append_sheet(wb, wsMetrics, "Global Metrics");
    }

    // 2. Trend Data Sheet
    const mrrTrend = this.store.mrrTrend();
    const enrollmentTrend = this.store.enrollmentTrend();
    
    if (mrrTrend.length) {
      const trendData = mrrTrend.map((m, i) => ({
        Month: m.label,
        'MRR ($)': m.value,
        'Enrollments': enrollmentTrend[i]?.value || 0
      }));
      const wsTrends = XLSX.utils.json_to_sheet(trendData);
      XLSX.utils.book_append_sheet(wb, wsTrends, "Monthly Trends");
    }

    // 3. Exam Market Share Sheet
    const distributions = this.store.examDistribution()?.distributions;
    if (distributions) {
      const examData = distributions.map(d => ({
        'Exam Name': d.exam,
        'Market Share (%)': d.percentage,
        'Estimated Volume': d.count
      }));
      const wsExams = XLSX.utils.json_to_sheet(examData);
      XLSX.utils.book_append_sheet(wb, wsExams, "Exam Distribution");
    }

    // Export Book
    XLSX.writeFile(wb, "EGradTutor_Revenue_Analytics.xlsx");
  }

}
