import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverallSummary } from './overall-summary';

describe('OverallSummary', () => {
  let component: OverallSummary;
  let fixture: ComponentFixture<OverallSummary>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OverallSummary]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OverallSummary);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
