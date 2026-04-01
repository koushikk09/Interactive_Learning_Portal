import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ScheduledTestsInstructions } from './scheduled-tests-instructions';

describe('ScheduledTestsInstructions', () => {
  let component: ScheduledTestsInstructions;
  let fixture: ComponentFixture<ScheduledTestsInstructions>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ScheduledTestsInstructions]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ScheduledTestsInstructions);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
