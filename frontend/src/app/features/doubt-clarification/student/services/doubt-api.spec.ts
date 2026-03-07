import { TestBed } from '@angular/core/testing';

import { DoubtApi } from './doubt-api';

describe('DoubtApi', () => {
  let service: DoubtApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(DoubtApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
