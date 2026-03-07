import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AnalyticsChartCard } from './analytics-chart-card';

describe('AnalyticsChartCard', () => {
  let component: AnalyticsChartCard;
  let fixture: ComponentFixture<AnalyticsChartCard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnalyticsChartCard]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AnalyticsChartCard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
