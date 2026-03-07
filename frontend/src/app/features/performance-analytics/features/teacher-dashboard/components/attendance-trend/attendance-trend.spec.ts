import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AttendanceTrend } from './attendance-trend';

describe('AttendanceTrend', () => {
  let component: AttendanceTrend;
  let fixture: ComponentFixture<AttendanceTrend>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AttendanceTrend]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AttendanceTrend);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
