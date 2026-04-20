import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';
import { AsyncPipe, NgFor, NgIf } from '@angular/common';
import { Observable } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';
import { LineService } from '../../services/line.service';
import { Line } from '../../models/line.model';
import { ThresholdFormComponent } from '../threshold-form/threshold-form.component';

@Component({
  selector: 'app-stations',
  standalone: true,
  imports: [AsyncPipe, NgFor, NgIf, MatCardModule, MatListModule, ThresholdFormComponent],
  templateUrl: './stations.component.html',
  styleUrl: './stations.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class StationsComponent implements OnInit {
  lines$!: Observable<Line[]>;
  selectedLine: Line | null = null;

  constructor(private readonly lineService: LineService) {}

  ngOnInit(): void {
    this.lines$ = this.lineService.getAll();
  }

  selectLine(line: Line): void {
    this.selectedLine = line;
  }
}
