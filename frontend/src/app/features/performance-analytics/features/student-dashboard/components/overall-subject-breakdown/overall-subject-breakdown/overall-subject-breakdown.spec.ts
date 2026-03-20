import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverallSubjectBreakdown } from './overall-subject-breakdown';

describe('OverallSubjectBreakdown', () => {
  let component: OverallSubjectBreakdown;
  let fixture: ComponentFixture<OverallSubjectBreakdown>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OverallSubjectBreakdown]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OverallSubjectBreakdown);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
