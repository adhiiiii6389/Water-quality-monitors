import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';
import { AsyncPipe, CommonModule, NgFor } from '@angular/common';
import { Observable, shareReplay, startWith, switchMap, timer } from 'rxjs';
import { DashboardService } from '../../services/dashboard.service';
import { DashboardStatus } from '../../models/dashboard.model';
import { LineStatusComponent } from '../line-status/line-status.component';
import { IncidentLogComponent } from '../incident-log/incident-log.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, AsyncPipe, NgFor, LineStatusComponent, IncidentLogComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class DashboardComponent implements OnInit {
  dashboardData$!: Observable<DashboardStatus>;

  constructor(private readonly dashboardService: DashboardService) {}

  ngOnInit(): void {
    this.dashboardData$ = timer(0, 30000).pipe(
      switchMap(() => this.dashboardService.getStatus()),
      shareReplay(1)
    );
  }
}
