import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AttemptAnalysis } from './attempt-analysis';

describe('AttemptAnalysis', () => {
  let component: AttemptAnalysis;
  let fixture: ComponentFixture<AttemptAnalysis>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AttemptAnalysis]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AttemptAnalysis);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
