import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, Input, OnChanges } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { NgChartsModule } from 'ng2-charts';
import { Chart, ChartConfiguration, registerables } from 'chart.js';
import annotationPlugin from 'chartjs-plugin-annotation';
import { Observable, map, shareReplay, switchMap, of } from 'rxjs';
import { ReadingService } from '../../services/reading.service';
import { HistoricalDay } from '../../models/reading.model';

Chart.register(...registerables, annotationPlugin);

@Component({
  selector: 'app-historical-trend',
  standalone: true,
  imports: [CommonModule, RouterLink, MatButtonModule, NgChartsModule],
  templateUrl: './historical-trend.component.html',
  styleUrl: './historical-trend.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class HistoricalTrendComponent implements OnChanges {
  @Input({ required: true }) lineId!: number;
  @Input() days = 7;

  chartData$!: Observable<ChartConfiguration<'line'>['data']>;

  readonly chartOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      x: { title: { display: true, text: 'Days' } },
      y: { min: 0, max: 220, title: { display: true, text: 'Value' } }
    },
    plugins: {
      legend: { display: true },
      annotation: {
        annotations: {
          phMin: { type: 'line', yMin: 6.5, yMax: 6.5, borderColor: '#3E7D5B', borderDash: [6, 4], borderWidth: 1 },
          phMax: { type: 'line', yMin: 8.5, yMax: 8.5, borderColor: '#3E7D5B', borderDash: [6, 4], borderWidth: 1 },
          turbidityMax: { type: 'line', yMin: 50, yMax: 50, borderColor: '#8B6340', borderDash: [6, 4], borderWidth: 1 },
          conductivityMin: { type: 'line', yMin: 100, yMax: 100, borderColor: '#1B3A2D', borderDash: [6, 4], borderWidth: 1 },
          conductivityMax: { type: 'line', yMin: 500, yMax: 500, borderColor: '#1B3A2D', borderDash: [6, 4], borderWidth: 1 }
        }
      }
    },
    elements: {
      line: { tension: 0.4 },
      point: { radius: 3 }
    }
  };

  constructor(private readonly readingService: ReadingService) {}

  ngOnChanges(): void {
    if (!this.lineId) {
      this.chartData$ = of({ labels: [], datasets: [] });
      return;
    }
    this.chartData$ = this.readingService.getHistory(this.lineId, this.days).pipe(
      map((history) => this.toChartData(history)),
      shareReplay(1)
    );
  }

  private toChartData(history: HistoricalDay[]): ChartConfiguration<'line'>['data'] {
    const labels = history.map((item) => item.day);
    return {
      labels,
      datasets: [
        {
          label: 'pH',
          data: history.map((item) => item.avgPh),
          borderColor: '#3E7D5B',
          backgroundColor: 'rgba(62,125,91,0.1)',
          fill: false
        },
        {
          label: 'Conductivity',
          data: history.map((item) => item.avgConductivity),
          borderColor: '#1B3A2D',
          backgroundColor: 'rgba(27,58,45,0.1)',
          fill: false
        },
        {
          label: 'Turbidity',
          data: history.map((item) => item.avgTurbidity),
          borderColor: '#8B6340',
          backgroundColor: 'rgba(139,99,64,0.1)',
          fill: false
        }
      ]
    };
  }
}
