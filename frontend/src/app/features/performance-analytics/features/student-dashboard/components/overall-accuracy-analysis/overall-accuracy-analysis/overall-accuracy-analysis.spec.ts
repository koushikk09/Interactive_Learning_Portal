import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverallAccuracyAnalysis } from './overall-accuracy-analysis';

describe('OverallAccuracyAnalysis', () => {
  let component: OverallAccuracyAnalysis;
  let fixture: ComponentFixture<OverallAccuracyAnalysis>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OverallAccuracyAnalysis]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OverallAccuracyAnalysis);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
