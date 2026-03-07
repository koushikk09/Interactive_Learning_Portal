import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AccuracyAnalysis } from './accuracy-analysis';

describe('AccuracyAnalysis', () => {
  let component: AccuracyAnalysis;
  let fixture: ComponentFixture<AccuracyAnalysis>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AccuracyAnalysis]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AccuracyAnalysis);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
