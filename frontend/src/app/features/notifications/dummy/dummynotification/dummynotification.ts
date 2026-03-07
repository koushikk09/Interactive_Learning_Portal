import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-dummy-notification',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="p-10 text-center">
      <h1 class="text-2xl font-bold text-gray-800 mb-4">
        Dummy Notification Page
      </h1>

      <p class="text-gray-600">
        Route: {{ route.snapshot.url.join('/') }}
      </p>

      <p class="mt-4 text-sm text-gray-400">
        This page will be replaced when actual module is built.
      </p>
    </div>
  `
})
export class DummyNotificationComponent {
  route = inject(ActivatedRoute);
}