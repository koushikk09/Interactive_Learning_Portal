import { Component, OnInit, OnDestroy, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterModule } from '@angular/router';
import { LucideAngularModule, Radio } from 'lucide-angular';
import { ThemeService } from '../dashboard-student/theme.service';
import { BreadcrumbComponent } from '../../../layouts/components/breadcrumb.component/breadcrumb.component';

@Component({
  selector: 'app-instructor-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule, BreadcrumbComponent, LucideAngularModule],
  templateUrl: './instructor-layout.component.html',
  styleUrls: ['./instructor-layout.component.css']
})
export class InstructorLayoutComponent implements OnInit, OnDestroy {

  readonly RadioIcon = Radio;

  constructor(private router: Router, public themeService: ThemeService) {}

  get darkMode() { return this.themeService.darkMode; }

  showUserDropdown = false;

  toggleDarkMode() { this.themeService.toggle(); }

  toggleUserDropdown(event: Event) {
    event.stopPropagation();
    this.showUserDropdown = !this.showUserDropdown;
  }

  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    const t = e.target as HTMLElement;
    if (!t.closest('.user-pill-wrap')) this.showUserDropdown = false;
  }

  goProfile() { this.showUserDropdown = false; this.router.navigate(['/instructor/profile']); }
  logout()    { this.showUserDropdown = false; this.router.navigate(['/login']); }

  ngOnInit()   {}
  ngOnDestroy(){}
}
