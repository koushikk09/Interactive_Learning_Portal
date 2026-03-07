import { Component, Input } from '@angular/core';
import { TestModel } from '../../models/test.model';
import { TestCard } from '../test-card/test-card';

@Component({
  selector: 'app-scheduled-tests',
  imports: [TestCard],
  templateUrl: './scheduled-tests.html',
  styleUrl: './scheduled-tests.css',
})
export class ScheduledTests {
@Input({required:true})
  tests!: TestModel[]
}
