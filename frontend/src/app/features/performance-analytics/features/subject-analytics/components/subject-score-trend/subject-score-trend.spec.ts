import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SubjectScoreTrend } from './subject-score-trend';

describe('SubjectScoreTrend', () => {
  let component: SubjectScoreTrend;
  let fixture: ComponentFixture<SubjectScoreTrend>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubjectScoreTrend]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SubjectScoreTrend);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
