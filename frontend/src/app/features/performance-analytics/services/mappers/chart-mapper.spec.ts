import { TestBed } from '@angular/core/testing';

import { ChartMapper } from './chart-mapper';

describe('ChartMapper', () => {
  let service: ChartMapper;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ChartMapper);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
