import { TestBed } from '@angular/core/testing';

import { LiveClass } from './live-class';

describe('LiveClass', () => {
  let service: LiveClass;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LiveClass);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
