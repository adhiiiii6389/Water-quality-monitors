import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Input, OnChanges } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ThresholdService } from '../../services/threshold.service';
import { Line } from '../../models/line.model';

@Component({
  selector: 'app-threshold-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatSnackBarModule],
  templateUrl: './threshold-form.component.html',
  styleUrl: './threshold-form.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ThresholdFormComponent implements OnChanges {
  @Input({ required: true }) line!: Line;

  readonly form = this.fb.nonNullable.group({
    phMin: [6.5, [Validators.required, Validators.min(0)]],
    phMax: [8.5, [Validators.required, Validators.min(0)]],
    turbidityMax: [50, [Validators.required, Validators.min(0)]],
    conductivityMin: [100, [Validators.required, Validators.min(0)]],
    conductivityMax: [500, [Validators.required, Validators.min(0)]]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly thresholdService: ThresholdService,
    private readonly snackBar: MatSnackBar,
    private readonly cdr: ChangeDetectorRef
  ) {}

  ngOnChanges(): void {
    if (this.line?.id) {
      this.thresholdService.getByLine(this.line.id).subscribe((threshold) => {
        this.form.patchValue(threshold);
        this.cdr.markForCheck();
      });
    }
  }

  save(): void {
    if (!this.line || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.thresholdService.update(this.line.id, { id: 0, lineId: this.line.id, ...this.form.getRawValue() }).subscribe(() => {
      this.snackBar.open('Thresholds updated', 'Close', { duration: 2500 });
    });
  }
}
