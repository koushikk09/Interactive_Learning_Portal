import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverallDifficultyAnalysis } from './overall-difficulty-analysis';

describe('OverallDifficultyAnalysis', () => {
  let component: OverallDifficultyAnalysis;
  let fixture: ComponentFixture<OverallDifficultyAnalysis>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OverallDifficultyAnalysis]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OverallDifficultyAnalysis);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
