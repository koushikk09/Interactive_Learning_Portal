import { Component, Input } from '@angular/core';
import { TestModel } from '../../models/test.model';

@Component({
  selector: 'app-dashboard-stats',
  standalone: true,   // ✅ VERY IMPORTANT
  imports: [],
  templateUrl: './dashboard-stats.html',
  styleUrl: './dashboard-stats.css',
})
export class DashboardStats {

  @Input({ required: true })
  tests!: TestModel[];

}