import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SubjectBreakdown } from './subject-breakdown';

describe('SubjectBreakdown', () => {
  let component: SubjectBreakdown;
  let fixture: ComponentFixture<SubjectBreakdown>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubjectBreakdown]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SubjectBreakdown);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
