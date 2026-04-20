import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { LineService } from '../../services/line.service';
import { IncidentService } from '../../services/incident.service';
import { Line } from '../../models/line.model';
import { IncidentDTO } from '../../models/incident.model';

@Component({
  selector: 'app-incident-modal',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatSnackBarModule],
  templateUrl: './incident-modal.component.html',
  styleUrl: './incident-modal.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class IncidentModalComponent implements OnInit {
  readonly INCIDENT_TYPES = ['pH Anomaly', 'Turbidity Spike', 'Conductivity Spike', 'System Error'];
  lines: Line[] = [];
  loading = false;

  readonly form = this.fb.group({
    lineId: [null as number | null, Validators.required],
    type: ['', Validators.required],
    assignedTo: [''],
    notes: ['']
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly dialogRef: MatDialogRef<IncidentModalComponent>,
    private readonly lineService: LineService,
    private readonly incidentService: IncidentService,
    private readonly snackBar: MatSnackBar,
    private readonly cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.lineService.getAll().subscribe((lines) => {
      this.lines = lines;
      this.cdr.markForCheck();
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading = true;
    const payload = this.form.getRawValue() as IncidentDTO;
    this.incidentService.create(payload).subscribe({
      next: (incident) => {
        this.loading = false;
        this.snackBar.open('Incident saved', 'Close', { duration: 2500 });
        this.dialogRef.close(incident);
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Failed to save incident', 'Close', { duration: 2500 });
      }
    });
  }

  cancel(): void {
    this.dialogRef.close(null);
  }
}
