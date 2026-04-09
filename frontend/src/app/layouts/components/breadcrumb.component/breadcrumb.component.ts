import { Component } from '@angular/core';
import {
  ActivatedRouteSnapshot,
  NavigationEnd,
  Router,
  RouterLink
} from '@angular/router';
import { filter } from 'rxjs';

interface BreadcrumbItem {
  label: string;
  url: string;
}

@Component({
  selector: 'app-breadcrumb',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './breadcrumb.component.html',
})
export class BreadcrumbComponent {
  private readonly hiddenRootSegments = new Set(['student', 'instructor', 'admin', 'parent']);

  breadcrumbs: BreadcrumbItem[] = [];

  constructor(private router: Router) {
    this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe(() => {
        this.breadcrumbs = this.buildBreadcrumbs(this.router.routerState.snapshot.root);
      });

    this.breadcrumbs = this.buildBreadcrumbs(this.router.routerState.snapshot.root);
  }

  private buildBreadcrumbs(route: ActivatedRouteSnapshot): BreadcrumbItem[] {
    const breadcrumbs: BreadcrumbItem[] = [];
    let currentRoute: ActivatedRouteSnapshot | null = route.firstChild;
    let currentUrl = '';

    while (currentRoute) {
      const segments = currentRoute.url.map(segment => segment.path).filter(Boolean);

      if (segments.length > 0) {
        currentUrl += `/${segments.join('/')}`;
      }

      const label = this.resolveLabel(currentRoute, segments);

      if (label && !this.hiddenRootSegments.has(label)) {
        breadcrumbs.push({
          label,
          url: currentUrl
        });
      }

      currentRoute = currentRoute.firstChild;
    }

    return breadcrumbs;
  }

  private resolveLabel(route: ActivatedRouteSnapshot, segments: string[]): string | null {
    const breadcrumbLabel = route.data['breadcrumb'];

    if (typeof breadcrumbLabel === 'string' && breadcrumbLabel.trim()) {
      return breadcrumbLabel.trim();
    }

    const firstStaticUrlSegment = segments.find(segment => !/^\d+$/.test(segment));
    if (firstStaticUrlSegment) {
      return firstStaticUrlSegment;
    }

    const routePath = route.routeConfig?.path ?? '';
    const firstStaticPathSegment = routePath
      .split('/')
      .find(segment => segment && !segment.startsWith(':'));

    return firstStaticPathSegment ?? null;
  }
}
