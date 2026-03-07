import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherPerformanceTable } from './teacher-performance-table';

describe('TeacherPerformanceTable', () => {
  let component: TeacherPerformanceTable;
  let fixture: ComponentFixture<TeacherPerformanceTable>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherPerformanceTable]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherPerformanceTable);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
