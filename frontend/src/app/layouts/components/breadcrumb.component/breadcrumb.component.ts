import { Component } from '@angular/core';
import { ActivatedRoute, NavigationEnd, Router, RouterLink } from '@angular/router';
import { filter } from 'rxjs';

@Component({
  selector: 'app-breadcrumb',
  standalone: true,
  imports: [RouterLink],   // ✅ THIS FIXES THE ERROR
  templateUrl: './breadcrumb.component.html',
})
export class BreadcrumbComponent {

  breadcrumbs: any[] = [];

  constructor(private router: Router, private route: ActivatedRoute) {

    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe(() => {
        this.breadcrumbs = this.buildBreadcrumb(this.route.root);
      });

  }

  buildBreadcrumb(route: ActivatedRoute, url: string = '', breadcrumbs: any[] = []): any[] {

  const children = route.children;

  if (children.length === 0) return breadcrumbs;

  for (let child of children) {

    const routeURL = child.snapshot.url.map(segment => segment.path).join('/');

    let nextUrl = url;

    if (routeURL !== '') {
      nextUrl += `/${routeURL}`;
    }

    const label = child.snapshot.data['breadcrumb'];

    // ✅ Only push if:
    // 1. label exists
    // 2. URL actually changed (prevents duplicates)
    if (label && nextUrl !== url) {
      breadcrumbs.push({ label, url: nextUrl });
    }

    return this.buildBreadcrumb(child, nextUrl, breadcrumbs);
  }

  return breadcrumbs;
}

}