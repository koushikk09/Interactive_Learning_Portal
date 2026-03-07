import {
  Component,
  OnInit,
  AfterViewInit,
  OnDestroy,
  HostListener,
  NgZone,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css'],
})
export class LandingComponent implements OnInit, AfterViewInit, OnDestroy {

  private canvas!: HTMLCanvasElement;
  private ctx!: CanvasRenderingContext2D;
  private particles: Particle[] = [];
  private animFrameId = 0;
  private resizeTimer: any;

  private cursorEl!: HTMLElement;
  private cursorRingEl!: HTMLElement;
  private spotlightEl!: HTMLElement;
  private ringX = 0;
  private ringY = 0;
  private mouseX = 0;
  private mouseY = 0;
  private ringRafId = 0;

  private srObserver!: IntersectionObserver;
  private progObserver!: IntersectionObserver;
  private counterObserver!: IntersectionObserver;

  constructor(private ngZone: NgZone) {}

  ngOnInit(): void {}

  ngAfterViewInit(): void {
    this.ngZone.runOutsideAngular(() => {
      setTimeout(() => {
        this.initCursor();
        this.initCanvas();
        this.initNavScroll();
        this.initScrollReveal();
        this.initProgressBars();
        this.initCounters();
        this.initCardTilt();
        this.initMagneticButtons();
        this.initSmoothScroll();   // ← now implemented
      }, 0);
    });
  }

  ngOnDestroy(): void {
    cancelAnimationFrame(this.animFrameId);
    cancelAnimationFrame(this.ringRafId);
    if (this.srObserver) this.srObserver.disconnect();
    if (this.progObserver) this.progObserver.disconnect();
    if (this.counterObserver) this.counterObserver.disconnect();
    clearTimeout(this.resizeTimer);
  }

  // ─────────────────────────────────────
  // CURSOR
  // ─────────────────────────────────────
  private initCursor(): void {
    this.cursorEl      = document.getElementById('cursor')      as HTMLElement;
    this.cursorRingEl  = document.getElementById('cursor-ring') as HTMLElement;
    this.spotlightEl   = document.getElementById('spotlight')   as HTMLElement;

    if (!this.cursorEl || !this.cursorRingEl) return;

    document.addEventListener('mousemove', (e) => {
      this.mouseX = e.clientX;
      this.mouseY = e.clientY;

      this.cursorEl.style.left = `${e.clientX}px`;
      this.cursorEl.style.top  = `${e.clientY}px`;

      if (this.spotlightEl) {
        this.spotlightEl.style.setProperty('--mx', `${e.clientX}px`);
        this.spotlightEl.style.setProperty('--my', `${e.clientY}px`);
      }
    });

    this.animateRing();
  }

  private animateRing(): void {
    this.ringX += (this.mouseX - this.ringX) * 0.12;
    this.ringY += (this.mouseY - this.ringY) * 0.12;

    if (this.cursorRingEl) {
      this.cursorRingEl.style.left = `${this.ringX}px`;
      this.cursorRingEl.style.top  = `${this.ringY}px`;
    }

    this.ringRafId = requestAnimationFrame(() => this.animateRing());
  }

  // ─────────────────────────────────────
  // CANVAS PARTICLES
  // ─────────────────────────────────────
  private initCanvas(): void {
    this.canvas = document.getElementById('hero-canvas') as HTMLCanvasElement;
    if (!this.canvas) return;

    const ctx = this.canvas.getContext('2d');
    if (!ctx) return;

    this.ctx = ctx;
    this.resizeCanvas();
    this.initParticles();
    this.animateCanvas();
  }

  private resizeCanvas(): void {
    const rect = this.canvas.getBoundingClientRect();
    this.canvas.width  = rect.width;
    this.canvas.height = rect.height;
  }

  private initParticles(): void {
    this.particles = Array.from({ length: 90 }, () =>
      new Particle(this.canvas.width, this.canvas.height)
    );
  }

  private animateCanvas(): void {
    if (!this.ctx || !this.canvas) return;

    const W = this.canvas.width;
    const H = this.canvas.height;

    this.ctx.clearRect(0, 0, W, H);
    this.particles.forEach(p => { p.update(W, H); p.draw(this.ctx); });

    this.animFrameId = requestAnimationFrame(() => this.animateCanvas());
  }

  @HostListener('window:resize')
  onResize(): void {
    clearTimeout(this.resizeTimer);
    this.resizeTimer = setTimeout(() => {
      this.resizeCanvas();
      this.initParticles();
    }, 150);
  }

  // ─────────────────────────────────────
  // NAV SCROLL SHADOW
  // ─────────────────────────────────────
  private initNavScroll(): void {
    const navbar = document.getElementById('navbar');
    if (!navbar) return;

    window.addEventListener('scroll', () => {
      navbar.classList.toggle('scrolled', window.scrollY > 20);
    });
  }

  // ─────────────────────────────────────
  // SCROLL REVEAL
  // ─────────────────────────────────────
  private initScrollReveal(): void {
    const els = document.querySelectorAll('.sr');

    this.srObserver = new IntersectionObserver(entries => {
      entries.forEach(e => {
        if (e.isIntersecting) {
          e.target.classList.add('visible');
          this.srObserver.unobserve(e.target);
        }
      });
    });

    els.forEach(el => this.srObserver.observe(el));
  }

  // ─────────────────────────────────────
  // PROGRESS BARS
  // ─────────────────────────────────────
  private initProgressBars(): void {
    const fills = document.querySelectorAll<HTMLElement>('.bc-prog-fill[data-width]');

    this.progObserver = new IntersectionObserver(entries => {
      entries.forEach(e => {
        if (e.isIntersecting) {
          const el = e.target as HTMLElement;
          const w  = el.getAttribute('data-width') || '0';
          el.style.width = `${w}%`;
          this.progObserver.unobserve(el);
        }
      });
    });

    fills.forEach(el => this.progObserver.observe(el));
  }

  // ─────────────────────────────────────
  // COUNTERS
  // ─────────────────────────────────────
  private initCounters(): void {
    const els = document.querySelectorAll<HTMLElement>('.stat-big-num[data-count]');

    this.counterObserver = new IntersectionObserver(entries => {
      entries.forEach(e => {
        if (e.isIntersecting) {
          const el     = e.target as HTMLElement;
          const target = parseFloat(el.getAttribute('data-count') || '0');
          const prefix = el.getAttribute('data-prefix') || '';
          const suffix = el.getAttribute('data-suffix') || '';

          let current  = 0;
          const duration = 2000;
          const steps    = 60;
          const increment = target / steps;

          const interval = setInterval(() => {
            current += increment;
            if (current >= target) {
              current = target;
              clearInterval(interval);
            }
            // Handle decimals like 1.4 and 4.9
            const display = Number.isInteger(target)
              ? Math.round(current).toLocaleString()
              : current.toFixed(1);
            el.textContent = `${prefix}${display}${suffix}`;
          }, duration / steps);

          this.counterObserver.unobserve(el);
        }
      });
    });

    els.forEach(el => this.counterObserver.observe(el));
  }

  // ─────────────────────────────────────
  // SMOOTH SCROLL  ← THE FIX
  // ─────────────────────────────────────
  private initSmoothScroll(): void {
    const NAV_HEIGHT = 68; // fixed navbar height in px

    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
      anchor.addEventListener('click', (e) => {
        e.preventDefault();

        const href = anchor.getAttribute('href');
        if (!href || href === '#') {
          // scroll to top if just '#'
          window.scrollTo({ top: 0, behavior: 'smooth' });
          return;
        }

        const target = document.querySelector(href);
        if (!target) return;

        const offsetTop =
          (target as HTMLElement).getBoundingClientRect().top
          + window.scrollY
          - NAV_HEIGHT;

        window.scrollTo({ top: offsetTop, behavior: 'smooth' });
      });
    });
  }

  private initCardTilt(): void {}
  private initMagneticButtons(): void {}
}

// ─────────────────────────────────────
// Particle class
// ─────────────────────────────────────
class Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  r: number;
  alpha: number;

  constructor(private W: number, private H: number) {
    this.x     = Math.random() * W;
    this.y     = Math.random() * H;
    this.vx    = (Math.random() - 0.5) * 0.5;
    this.vy    = (Math.random() - 0.5) * 0.5;
    this.r     = Math.random() * 1.6 + 0.4;
    this.alpha = Math.random() * 0.5 + 0.2;
  }

  update(W: number, H: number): void {
    this.x += this.vx;
    this.y += this.vy;
    if (this.x < 0 || this.x > W) this.vx *= -1;
    if (this.y < 0 || this.y > H) this.vy *= -1;
  }

  draw(ctx: CanvasRenderingContext2D): void {
    ctx.beginPath();
    ctx.arc(this.x, this.y, this.r, 0, Math.PI * 2);
    ctx.fillStyle = `rgba(255,255,255,${this.alpha})`;
    ctx.fill();
  }
}
