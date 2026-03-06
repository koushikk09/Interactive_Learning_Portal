import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { GravityCanvasService } from '../../../../services/gravity-canvas.service';

@Component({
  selector: 'app-role-selection',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './role-selection.component.html',
  styleUrls: ['./role-selection.component.css']
})
export class RoleSelectionComponent implements AfterViewInit, OnDestroy {

  @ViewChild('gravityCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('rightPanel')    panelRef!:  ElementRef<HTMLDivElement>;

  constructor(private router: Router, private gravity: GravityCanvasService) {}

  ngAfterViewInit() {
    this.gravity.init(this.canvasRef.nativeElement, this.panelRef.nativeElement);
  }

  ngOnDestroy() {
    this.gravity.destroy();
  }

  goToStudent() {
    document.querySelector('.role-card.student')?.classList.add('clicked');
    setTimeout(() => this.router.navigate(['/register/student']), 200);
  }

  goToInstructor() {
    document.querySelector('.role-card.instructor')?.classList.add('clicked');
    setTimeout(() => this.router.navigate(['/register/instructor']), 200);
  }

  goToAdmin() {
    document.querySelector('.role-card.admin')?.classList.add('clicked');
    setTimeout(() => this.router.navigate(['/register/admin']), 200);
  }

  goToLogin() { this.router.navigate(['/login']); }
  goToHome()  { this.router.navigate(['/home']);  }
}
