import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { authGuard } from './auth/auth.guard';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { EmployeesComponent } from './employees/employees.component';
import { HomeComponent } from './home/home.component';
import { RiskDashboardComponent } from './risk/risk-dashboard/risk-dashboard.component';
import { AttendanceComponent } from './attendance/attendance.component';
import { AssistantComponent } from './assistant/assistant.component';
import { TenantAdminComponent } from './admin/tenant-admin.component';
import { ShellComponent } from './layout/shell.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: '',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      { path: '', component: HomeComponent },
      { path: 'employees', component: EmployeesComponent },
      { path: 'attendance', component: AttendanceComponent },
      { path: 'risk', component: RiskDashboardComponent },
      { path: 'assistant', component: AssistantComponent },
      { path: 'admin', component: TenantAdminComponent }
    ]
  },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
