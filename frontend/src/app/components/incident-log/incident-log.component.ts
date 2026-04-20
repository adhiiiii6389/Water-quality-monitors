import { ChangeDetectionStrategy, Component, OnInit } from '@angular/core';
import { AsyncPipe, DatePipe, NgClass, NgFor, NgIf } from '@angular/common';
import { BehaviorSubject, Observable, startWith, switchMap } from 'rxjs';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { IncidentService } from '../../services/incident.service';
import { Incident } from '../../models/incident.model';
import { IncidentModalComponent } from '../incident-modal/incident-modal.component';

@Component({
  selector: 'app-incident-log',
  standalone: true,
  imports: [AsyncPipe, DatePipe, NgIf, NgFor, NgClass, RouterLink, MatCardModule, MatTableModule, MatButtonModule, MatDialogModule],
  templateUrl: './incident-log.component.html',
  styleUrl: './incident-log.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class IncidentLogComponent implements OnInit {
  private readonly refresh$ = new BehaviorSubject<void>(undefined);
  incidents$!: Observable<Incident[]>;
  activeCount$ = this.incidentService.getActiveCount();
  readonly columns = ['date', 'type', 'status', 'assignedTo'];

  constructor(private readonly incidentService: IncidentService, private readonly dialog: MatDialog) {}

  ngOnInit(): void {
    this.incidents$ = this.refresh$.pipe(
      switchMap(() => this.incidentService.getAll()),
      startWith([] as Incident[])
    );
  }

  openNewIncidentModal(): void {
    this.dialog.open(IncidentModalComponent, { width: '520px' }).afterClosed().subscribe((saved) => {
      if (saved) {
        this.refresh$.next();
        this.activeCount$ = this.incidentService.getActiveCount();
      }
    });
  }
}
