import { Component, HostListener } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { ThemeService } from './theme.service';

export interface NavItem {
  label: string;
  path: string;
  icon: string;
  exact: boolean;
}

export interface NavSection {
  heading: string;
  items: NavItem[];
}

@Component({
  selector: 'app-shell',
  templateUrl: './shell.component.html',
  styleUrls: ['./shell.component.scss']
})
export class ShellComponent {
  desktopSidebarCollapsed = false;
  mobileDrawerOpen = false;

  readonly navSections: NavSection[] = [
    {
      heading: 'Operations',
      items: [
        { label: 'Overview', path: '/', icon: 'pi pi-chart-bar', exact: true },
        { label: 'Employees', path: '/employees', icon: 'pi pi-users', exact: false },
        { label: 'Attendance', path: '/attendance', icon: 'pi pi-clock', exact: false }
      ]
    },
    {
      heading: 'Intelligence & Admin',
      items: [
        { label: 'Risk intelligence', path: '/risk', icon: 'pi pi-shield', exact: false },
        { label: 'AI Assistant', path: '/assistant', icon: 'pi pi-comments', exact: false },
        { label: 'Tenant Admin', path: '/admin', icon: 'pi pi-building', exact: false }
      ]
    }
  ];

  constructor(
    private readonly auth: AuthService,
    private readonly router: Router,
    public readonly theme: ThemeService
  ) {}

  get isDark(): boolean {
    return this.theme.isDark;
  }

  get isMenuExpanded(): boolean {
    if (this.isMobileViewport()) {
      return this.mobileDrawerOpen;
    }
    return !this.desktopSidebarCollapsed;
  }

  toggleMenu(): void {
    if (this.isMobileViewport()) {
      this.mobileDrawerOpen = !this.mobileDrawerOpen;
    } else {
      this.desktopSidebarCollapsed = !this.desktopSidebarCollapsed;
    }
  }

  closeMobileDrawer(): void {
    this.mobileDrawerOpen = false;
  }

  toggleTheme(): void {
    this.theme.toggle();
  }

  skipToMain(event: Event): void {
    event.preventDefault();
    const main = document.getElementById('main-content');
    main?.focus();
  }

  logout(): void {
    this.mobileDrawerOpen = false;
    this.auth.logout();
    this.router.navigateByUrl('/login');
  }

  @HostListener('window:resize')
  onWindowResize(): void {
    if (!this.isMobileViewport() && this.mobileDrawerOpen) {
      this.mobileDrawerOpen = false;
    }
  }

  private isMobileViewport(): boolean {
    return typeof window !== 'undefined' && window.innerWidth <= 991;
  }
}
