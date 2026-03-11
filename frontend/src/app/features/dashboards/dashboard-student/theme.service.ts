import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  darkMode = false;
  toggle() { this.darkMode = !this.darkMode; }
}
