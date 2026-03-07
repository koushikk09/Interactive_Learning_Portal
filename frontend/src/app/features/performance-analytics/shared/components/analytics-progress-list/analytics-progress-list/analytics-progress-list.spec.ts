import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AnalyticsProgressList } from './analytics-progress-list';

describe('AnalyticsProgressList', () => {
  let component: AnalyticsProgressList;
  let fixture: ComponentFixture<AnalyticsProgressList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnalyticsProgressList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AnalyticsProgressList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
