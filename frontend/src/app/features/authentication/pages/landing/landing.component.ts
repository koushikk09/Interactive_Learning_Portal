import { Component, OnInit, OnDestroy, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent implements OnInit, OnDestroy {

  scrolled = false;
  private observer!: IntersectionObserver;

  ngOnInit() {
    this.initScrollReveal();
    this.animateProgressBars();
  }

  @HostListener('window:scroll')
  onScroll() {
    this.scrolled = window.scrollY > 40;
  }

  private initScrollReveal() {
    this.observer = new IntersectionObserver(
      (entries) => {
        entries.forEach(entry => {
          if (entry.isIntersecting) {
            entry.target.classList.add('visible');
          }
        });
      },
      { threshold: 0.12, rootMargin: '0px 0px -40px 0px' }
    );

    setTimeout(() => {
      document.querySelectorAll('.reveal').forEach(el => this.observer.observe(el));
    }, 100);
  }

  private animateProgressBars() {
    setTimeout(() => {
      document.querySelectorAll('.prog-fill').forEach(el => {
        const el2 = el as HTMLElement;
        const w = el2.style.width;
        el2.style.width = '0';
        setTimeout(() => { el2.style.width = w; }, 600);
      });
    }, 400);
  }

  ngOnDestroy() {
    if (this.observer) this.observer.disconnect();
  }
}
