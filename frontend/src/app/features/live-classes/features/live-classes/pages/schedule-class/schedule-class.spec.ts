import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ScheduleClass } from './schedule-class';

describe('ScheduleClass', () => {
  let component: ScheduleClass;
  let fixture: ComponentFixture<ScheduleClass>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ScheduleClass]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ScheduleClass);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
