import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';
import { AsyncPipe, CommonModule, DatePipe } from '@angular/common';
import { interval, map, Observable, startWith, switchMap, shareReplay } from 'rxjs';
import { IncidentService } from '../../services/incident.service';

@Component({
  selector: 'app-status-bar',
  standalone: true,
  imports: [CommonModule, AsyncPipe, DatePipe],
  templateUrl: './status-bar.component.html',
  styleUrl: './status-bar.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class StatusBarComponent implements OnInit {
  systemTime$!: Observable<Date>;
  activeCount$!: Observable<{ count: number }>;

  constructor(private readonly incidentService: IncidentService) {}

  ngOnInit(): void {
    this.systemTime$ = interval(1000).pipe(startWith(0), map(() => new Date()), shareReplay(1));
    this.activeCount$ = interval(30000).pipe(startWith(0), switchMap(() => this.incidentService.getActiveCount()), shareReplay(1));
  }
}
