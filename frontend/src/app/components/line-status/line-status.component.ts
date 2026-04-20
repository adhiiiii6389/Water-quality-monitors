import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatIconModule } from '@angular/material/icon';
import { LineMetric } from '../../models/dashboard.model';
import { HistoricalTrendComponent } from '../historical-trend/historical-trend.component';

@Component({
  selector: 'app-line-status',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatSlideToggleModule, MatIconModule, HistoricalTrendComponent],
  templateUrl: './line-status.component.html',
  styleUrl: './line-status.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LineStatusComponent {
  @Input({ required: true }) lineMetric!: LineMetric;
}
