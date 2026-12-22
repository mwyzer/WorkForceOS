import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { RouterTestingModule } from '@angular/router/testing';
import { ButtonModule } from 'primeng/button';
import { SidebarModule } from 'primeng/sidebar';
import { ShellComponent } from './shell.component';

describe('ShellComponent', () => {
  beforeEach(() =>
    TestBed.configureTestingModule({
      imports: [
        RouterTestingModule,
        HttpClientTestingModule,
        NoopAnimationsModule,
        ButtonModule,
        SidebarModule
      ],
      declarations: [ShellComponent]
    })
  );

  it('renders all six navigation items in vertical Sakai menu groups', () => {
    const fixture = TestBed.createComponent(ShellComponent);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const links = el.querySelectorAll('.sakai-sidebar .sakai-menu .sakai-link');
    expect(links.length).toBe(6);
    expect(Array.from(links).map((link) => link.textContent?.trim())).toEqual([
      'Overview',
      'Employees',
      'Attendance',
      'Risk intelligence',
      'AI Assistant',
      'Tenant Admin'
    ]);
  });
});
