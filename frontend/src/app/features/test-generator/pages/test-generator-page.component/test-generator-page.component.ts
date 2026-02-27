import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterModule } from '@angular/router';
import { ScheduledTestsComponent} from '../../components/scheduled-tests/scheduled-tests.component/scheduled-tests.component';
import { CustomTestsComponent } from '../../components/custom-tests/custom-tests.component/custom-tests.component';
import { PracticeTestsComponent } from '../../components/practice-tests/practice-tests.component/practice-tests.component';

type TabType = 'scheduled' | 'custom' | 'practice';

@Component({
  selector: 'app-test-generator-page',
  standalone: true,
  imports: [CommonModule, ScheduledTestsComponent, CustomTestsComponent, PracticeTestsComponent],
  templateUrl: './test-generator-page.component.html',
})
export class TestGeneratorPageComponent {
  selectedTab = signal<TabType>('scheduled');
}