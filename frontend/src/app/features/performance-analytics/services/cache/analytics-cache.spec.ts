import { TestBed } from '@angular/core/testing';

import { AnalyticsCache } from './analytics-cache';

describe('AnalyticsCache', () => {
  let service: AnalyticsCache;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AnalyticsCache);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
