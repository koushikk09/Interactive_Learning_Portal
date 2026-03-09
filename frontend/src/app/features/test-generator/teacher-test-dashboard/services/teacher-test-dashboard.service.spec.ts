import { TestBed } from '@angular/core/testing';

import { TeacherTestDashboardService } from './teacher-test-dashboard.service';

describe('TeacherTestDashboardService', () => {
  let service: TeacherTestDashboardService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TeacherTestDashboardService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
