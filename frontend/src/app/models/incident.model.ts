export interface Incident {
  id: number;
  lineId: number;
  type: string;
  status: 'Active' | 'Resolved';
  assignedTo: string;
  notes: string;
  createdAt: string;
  resolvedAt?: string;
}

export interface IncidentDTO {
  lineId: number;
  type: string;
  assignedTo: string;
  notes: string;
}
