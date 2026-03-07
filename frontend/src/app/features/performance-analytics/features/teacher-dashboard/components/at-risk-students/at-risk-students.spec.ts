import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AtRiskStudents } from './at-risk-students';

describe('AtRiskStudents', () => {
  let component: AtRiskStudents;
  let fixture: ComponentFixture<AtRiskStudents>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AtRiskStudents]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AtRiskStudents);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
