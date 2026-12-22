import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type ThemeMode = 'light' | 'dark';

const THEME_STORAGE_KEY = 'workforceos.theme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly modeSubject: BehaviorSubject<ThemeMode>;
  readonly mode$;

  constructor() {
    const initial = this.resolveInitialTheme();
    this.modeSubject = new BehaviorSubject<ThemeMode>(initial);
    this.mode$ = this.modeSubject.asObservable();
    this.applyToDocument(initial);
  }

  get mode(): ThemeMode {
    return this.modeSubject.value;
  }

  get isDark(): boolean {
    return this.modeSubject.value === 'dark';
  }

  toggle(): void {
    this.setMode(this.isDark ? 'light' : 'dark');
  }

  setMode(mode: ThemeMode): void {
    this.modeSubject.next(mode);
    try {
      localStorage.setItem(THEME_STORAGE_KEY, mode);
    } catch {
      // Ignore storage access errors in restricted contexts.
    }
    this.applyToDocument(mode);
  }

  private resolveInitialTheme(): ThemeMode {
    try {
      const saved = localStorage.getItem(THEME_STORAGE_KEY);
      if (saved === 'light' || saved === 'dark') {
        return saved;
      }
    } catch {
      // Fall through to media query check.
    }
    if (typeof window !== 'undefined' && window.matchMedia?.('(prefers-color-scheme: dark)').matches) {
      return 'dark';
    }
    return 'light';
  }

  private applyToDocument(mode: ThemeMode): void {
    if (typeof document !== 'undefined') {
      document.documentElement.setAttribute('data-theme', mode);
      document.documentElement.style.colorScheme = mode;
    }
  }
}
