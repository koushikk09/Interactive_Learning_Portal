import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink, RouterModule } from '@angular/router';
import { ScheduledTestsComponent } from '../../../scheduled-tests/components/student/scheduled-tests.component/scheduled-tests.component';
import { CustomTestsComponent } from '../../../custom-tests/components/custom-tests.component/custom-tests.component';
import { PracticeTestsComponent } from '../../../practice-tests/components/practice-tests.component/practice-tests.component';

type TabType = 'scheduled' | 'custom' | 'practice';

@Component({
  selector: 'app-test-generator-page',
  standalone: true,
  imports: [CommonModule, ScheduledTestsComponent, CustomTestsComponent, PracticeTestsComponent],
  templateUrl: './test-generator-page.component.html',
})
export class TestGeneratorPageComponent {
  constructor(private route: ActivatedRoute) {}

  selectedTab = signal<TabType>('scheduled');

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const tab = params.get('tab');

      if (tab === 'scheduled' || tab === 'custom' || tab === 'practice') {
        this.selectedTab.set(tab);
      }
    });
  }
}
