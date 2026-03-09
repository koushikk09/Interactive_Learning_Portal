import { TestBed } from '@angular/core/testing';

import { ResponseApi } from './response-api';

describe('ResponseApi', () => {
  let service: ResponseApi;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ResponseApi);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
