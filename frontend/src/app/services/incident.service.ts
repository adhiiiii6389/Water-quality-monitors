import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Incident, IncidentDTO } from '../models/incident.model';

@Injectable({ providedIn: 'root' })
export class IncidentService {
  constructor(private readonly api: ApiService) {}

  getAll(status?: string): Observable<Incident[]> {
    return status ? this.api.get<Incident[]>(`/incidents?status=${encodeURIComponent(status)}`) : this.api.get<Incident[]>('/incidents');
  }

  create(dto: IncidentDTO): Observable<Incident> {
    return this.api.post<Incident>('/incidents', dto);
  }

  update(id: number, data: Partial<Incident>): Observable<Incident> {
    return this.api.put<Incident>(`/incidents/${id}`, data);
  }

  getActiveCount(): Observable<{ count: number }> {
    return this.api.get<{ count: number }>('/incidents/count/active');
  }
}
