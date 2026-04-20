import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { DashboardStatus } from '../models/dashboard.model';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  constructor(private readonly api: ApiService) {}

  getStatus(): Observable<DashboardStatus> {
    return this.api.get<DashboardStatus>('/dashboard/status');
  }
}
