import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherTestDashboardPage } from './teacher-test-dashboard.page';

describe('TeacherTestDashboardPage', () => {
  let component: TeacherTestDashboardPage;
  let fixture: ComponentFixture<TeacherTestDashboardPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherTestDashboardPage]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherTestDashboardPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
