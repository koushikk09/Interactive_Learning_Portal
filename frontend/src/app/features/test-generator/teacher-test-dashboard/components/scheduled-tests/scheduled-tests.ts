import { Component, Input, inject } from '@angular/core';
import { TestModel } from '../../models/test.model';
import { TestCard } from '../test-card/test-card';
import { Router } from '@angular/router';
import { scheduledTestsLink } from '../../../scheduled-tests/services/sme-route.helper';

@Component({
  selector: 'app-scheduled-tests',
  imports: [TestCard],
  templateUrl: './scheduled-tests.html',
  styleUrl: './scheduled-tests.css',
})
export class ScheduledTests {
  @Input({required:true})
  tests!: TestModel[]

  private readonly router = inject(Router);

  onViewTest(testId: number): void {
    this.router.navigate(scheduledTestsLink(testId, 'view'));
  }

  onEditTest(testId: number): void {
    this.router.navigate(scheduledTestsLink(testId, 'edit'));
  }
}
