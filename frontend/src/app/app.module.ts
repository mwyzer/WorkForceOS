import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { SidebarModule } from 'primeng/sidebar';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';

import { AuthInterceptor } from './auth/auth.interceptor';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { EmployeesComponent } from './employees/employees.component';
import { HomeComponent } from './home/home.component';
import { RiskDashboardComponent } from './risk/risk-dashboard/risk-dashboard.component';
import { RiskPipelineComponent } from './risk/risk-pipeline/risk-pipeline.component';
import { RiskChartsComponent } from './risk/risk-charts/risk-charts.component';
import { RiskAssessmentsComponent } from './risk/risk-assessments/risk-assessments.component';
import { AssistantComponent } from './assistant/assistant.component';
import { AttendanceComponent } from './attendance/attendance.component';
import { TenantAdminComponent } from './admin/tenant-admin.component';
import { ShellComponent } from './layout/shell.component';

@NgModule({
  declarations: [
    AppComponent,
    LoginComponent,
    RegisterComponent,
    HomeComponent,
    EmployeesComponent,
    AttendanceComponent,
    AssistantComponent,
    TenantAdminComponent,
    RiskDashboardComponent,
    RiskPipelineComponent,
    RiskChartsComponent,
    RiskAssessmentsComponent,
    ShellComponent
  ],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    ButtonModule,
    TableModule,
    TagModule,
    DialogModule,
    InputTextModule,
    SidebarModule,
    AppRoutingModule
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
