import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';
import { AsyncPipe, DatePipe, NgClass, NgFor } from '@angular/common';
import { BehaviorSubject, Observable, switchMap } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { IncidentService } from '../../services/incident.service';
import { Incident } from '../../models/incident.model';

@Component({
  selector: 'app-incidents',
  standalone: true,
  imports: [AsyncPipe, DatePipe, NgFor, NgClass, MatCardModule, MatTableModule, MatButtonModule],
  templateUrl: './incidents.component.html',
  styleUrl: './incidents.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class IncidentsComponent implements OnInit {
  readonly columns = ['date', 'type', 'status', 'assignedTo', 'action'];
  private readonly refresh$ = new BehaviorSubject<void>(undefined);
  incidents$!: Observable<Incident[]>;

  constructor(private readonly incidentService: IncidentService) {}

  ngOnInit(): void {
    this.incidents$ = this.refresh$.pipe(switchMap(() => this.incidentService.getAll()));
  }

  resolve(id: number): void {
    this.incidentService.update(id, { status: 'Resolved' } as Partial<Incident>).subscribe(() => this.refresh$.next());
  }
}
