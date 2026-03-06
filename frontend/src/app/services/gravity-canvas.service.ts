/**
 * gravity-canvas.service.ts
 * Drop this in your services/ folder.
 * Each auth component calls init() in ngAfterViewInit and destroy() in ngOnDestroy.
 */
import { Injectable } from '@angular/core';

type ShapeKind = 'circle' | 'ring' | 'square' | 'triangle' | 'dot' | 'cross' | 'hexagon';

interface Particle {
  x: number; y: number;
  vx: number; vy: number;
  radius: number;
  kind: ShapeKind;
  color: string;
  alpha: number;
  rotation: number;
  rotSpeed: number;
  mass: number;
  baseX: number; baseY: number;
}

@Injectable({ providedIn: 'root' })
export class GravityCanvasService {

  private ctx!: CanvasRenderingContext2D;
  private canvas!: HTMLCanvasElement;
  private panel!: HTMLElement;
  private particles: Particle[] = [];
  private animId = 0;
  private mouse = { x: -9999, y: -9999 };
  private obs!: ResizeObserver;

  // ── Tuning ──
  private REPEL_R   = 130;
  private REPEL_STR = 7000;
  private ANTIGRAV  = 0.014;
  private DAMPING   = 0.968;
  private RETURN    = 0.016;
  private COUNT     = 32;

  private COLORS = [
    'rgba(37,99,235,',
    'rgba(59,130,246,',
    'rgba(96,165,250,',
    'rgba(147,197,253,',
    'rgba(30,64,175,',
    'rgba(219,234,254,',
    'rgba(99,102,241,',   // indigo accent
  ];

  init(canvas: HTMLCanvasElement, panel: HTMLElement) {
    this.canvas = canvas;
    this.panel  = panel;
    this.ctx    = canvas.getContext('2d')!;

    this.resize();
    this.spawn();
    this.bindEvents();
    this.loop();

    this.obs = new ResizeObserver(() => {
      this.resize();
      this.particles.forEach(p => {
        p.baseX = Math.random() * canvas.width;
        p.baseY = Math.random() * canvas.height;
      });
    });
    this.obs.observe(panel);
  }

  destroy() {
    cancelAnimationFrame(this.animId);
    this.obs?.disconnect();
    this.panel?.removeEventListener('mousemove',  this.onMove);
    this.panel?.removeEventListener('mouseleave', this.onLeave);
    this.panel?.removeEventListener('click',      this.onClick);
  }

  private resize() {
    this.canvas.width  = this.panel.offsetWidth;
    this.canvas.height = this.panel.offsetHeight;
  }

  private spawn() {
    const kinds: ShapeKind[] = ['circle','ring','square','triangle','dot','cross','hexagon'];
    const { canvas, COLORS } = this;
    this.particles = Array.from({ length: this.COUNT }, () => {
      const bx = Math.random() * canvas.width;
      const by = Math.random() * canvas.height;
      const r  = 5 + Math.random() * 20;
      return {
        x: bx, y: by,
        vx: (Math.random() - 0.5) * 1.2,
        vy: (Math.random() - 0.5) * 1.2,
        radius: r,
        kind: kinds[Math.floor(Math.random() * kinds.length)],
        color: COLORS[Math.floor(Math.random() * COLORS.length)],
        alpha: 0.14 + Math.random() * 0.24,
        rotation: Math.random() * Math.PI * 2,
        rotSpeed: (Math.random() - 0.5) * 0.02,
        mass: r * 0.55,
        baseX: bx, baseY: by,
      } as Particle;
    });
  }

  private onMove = (e: MouseEvent) => {
    const rect = this.panel.getBoundingClientRect();
    this.mouse.x = e.clientX - rect.left;
    this.mouse.y = e.clientY - rect.top;
  };
  private onLeave = () => { this.mouse.x = -9999; this.mouse.y = -9999; };

  // Click burst — scatter nearby particles
  private onClick = (e: MouseEvent) => {
    const rect = this.panel.getBoundingClientRect();
    const cx = e.clientX - rect.left;
    const cy = e.clientY - rect.top;
    this.particles.forEach(p => {
      const dx = p.x - cx, dy = p.y - cy;
      const d = Math.sqrt(dx*dx + dy*dy) || 1;
      if (d < 180) {
        const f = (180 - d) / 180 * 12;
        p.vx += (dx/d) * f;
        p.vy += (dy/d) * f;
      }
    });
  };

  private bindEvents() {
    this.panel.addEventListener('mousemove',  this.onMove);
    this.panel.addEventListener('mouseleave', this.onLeave);
    this.panel.addEventListener('click',      this.onClick);
  }

  private loop = () => {
    this.animId = requestAnimationFrame(this.loop);
    const { ctx, canvas } = this;
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    this.update(canvas.width, canvas.height);
  };

  private update(w: number, h: number) {
    const { ctx, particles, mouse } = this;

    // Draw connection lines
    for (let i = 0; i < particles.length; i++) {
      for (let j = i+1; j < particles.length; j++) {
        const a = particles[i], b = particles[j];
        const dx = a.x-b.x, dy = a.y-b.y;
        const d = Math.sqrt(dx*dx+dy*dy);
        if (d < 100) {
          ctx.save();
          ctx.globalAlpha = (1 - d/100) * 0.09;
          ctx.strokeStyle = '#3b82f6';
          ctx.lineWidth = 1.2;
          ctx.beginPath();
          ctx.moveTo(a.x, a.y);
          ctx.lineTo(b.x, b.y);
          ctx.stroke();
          ctx.restore();
        }
      }
    }

    for (const p of particles) {
      // Cursor repulsion
      const dx = p.x - mouse.x, dy = p.y - mouse.y;
      const d = Math.sqrt(dx*dx + dy*dy) || 1;
      if (d < this.REPEL_R) {
        const force = (this.REPEL_R - d) / this.REPEL_R;
        const str = (this.REPEL_STR * force * force) / p.mass;
        p.vx += (dx/d) * str * 0.01;
        p.vy += (dy/d) * str * 0.01;
      }

      // Anti-gravity (upward lift)
      p.vy -= this.ANTIGRAV;

      // Elastic return to home
      p.vx += (p.baseX - p.x) * this.RETURN;
      p.vy += (p.baseY - p.y) * this.RETURN;

      // Damping
      p.vx *= this.DAMPING;
      p.vy *= this.DAMPING;

      p.x += p.vx;
      p.y += p.vy;
      p.rotation += p.rotSpeed;

      // Soft bounds
      const pad = p.radius + 4;
      if (p.x < pad)     { p.x = pad;     p.vx =  Math.abs(p.vx) * 0.5; }
      if (p.x > w - pad) { p.x = w - pad; p.vx = -Math.abs(p.vx) * 0.5; }
      if (p.y < pad)     { p.y = pad;     p.vy =  Math.abs(p.vy) * 0.5; }
      if (p.y > h - pad) { p.y = h - pad; p.vy = -Math.abs(p.vy) * 0.5; }

      this.draw(ctx, p);
    }
  }

  private draw(ctx: CanvasRenderingContext2D, p: Particle) {
    ctx.save();
    ctx.globalAlpha = p.alpha;
    ctx.translate(p.x, p.y);
    ctx.rotate(p.rotation);

    const fill   = p.color + p.alpha + ')';
    const stroke = p.color + Math.min(p.alpha * 1.6, 0.6) + ')';
    const r = p.radius;

    switch (p.kind) {
      case 'circle':
        ctx.beginPath();
        ctx.arc(0, 0, r, 0, Math.PI*2);
        ctx.fillStyle = fill;
        ctx.fill();
        break;

      case 'ring':
        ctx.beginPath();
        ctx.arc(0, 0, r, 0, Math.PI*2);
        ctx.strokeStyle = stroke;
        ctx.lineWidth = 2.5;
        ctx.stroke();
        // Inner dot
        ctx.beginPath();
        ctx.arc(0, 0, r*0.2, 0, Math.PI*2);
        ctx.fillStyle = stroke;
        ctx.fill();
        break;

      case 'square':
        ctx.beginPath();
        ctx.roundRect(-r*0.7, -r*0.7, r*1.4, r*1.4, r*0.2);
        ctx.fillStyle = fill;
        ctx.fill();
        break;

      case 'triangle':
        ctx.beginPath();
        ctx.moveTo(0, -r);
        ctx.lineTo(r*0.87, r*0.5);
        ctx.lineTo(-r*0.87, r*0.5);
        ctx.closePath();
        ctx.fillStyle = fill;
        ctx.fill();
        break;

      case 'dot':
        ctx.beginPath();
        ctx.arc(0, 0, r*0.4, 0, Math.PI*2);
        ctx.fillStyle = stroke;
        ctx.fill();
        break;

      case 'cross': {
        const arm = r*0.9, w = r*0.28;
        ctx.beginPath();
        ctx.rect(-arm, -w, arm*2, w*2);
        ctx.rect(-w, -arm, w*2, arm*2);
        ctx.fillStyle = fill;
        ctx.fill();
        break;
      }

      case 'hexagon': {
        ctx.beginPath();
        for (let i = 0; i < 6; i++) {
          const angle = (Math.PI/3)*i - Math.PI/6;
          i === 0 ? ctx.moveTo(r*Math.cos(angle), r*Math.sin(angle))
                  : ctx.lineTo(r*Math.cos(angle), r*Math.sin(angle));
        }
        ctx.closePath();
        ctx.strokeStyle = stroke;
        ctx.lineWidth = 2;
        ctx.stroke();
        break;
      }
    }

    ctx.restore();
  }
}
