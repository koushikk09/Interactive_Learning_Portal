import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ScheduledTests } from './scheduled-tests';

describe('ScheduledTests', () => {
  let component: ScheduledTests;
  let fixture: ComponentFixture<ScheduledTests>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ScheduledTests]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ScheduledTests);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
