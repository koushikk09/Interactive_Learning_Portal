import { TestBed } from '@angular/core/testing';

import { DoubtApiService } from './doubt-api';

describe('DoubtApiService', () => {
  let service: DoubtApiService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(DoubtApiService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
