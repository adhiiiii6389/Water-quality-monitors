import { Routes } from '@angular/router';
import { LayoutComponent } from './components/layout/layout.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { StationsComponent } from './components/stations/stations.component';
import { ReportsComponent } from './components/reports/reports.component';
import { IncidentsComponent } from './components/incidents/incidents.component';

export const routes: Routes = [
  {
    path: '',
    component: LayoutComponent,
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardComponent },
      { path: 'stations', component: StationsComponent },
      { path: 'incidents', component: IncidentsComponent },
      { path: 'reports', component: ReportsComponent },
      { path: '**', redirectTo: 'dashboard' }
    ]
  }
];
